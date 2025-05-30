package com.dalab.autolabel.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dalab.autolabel.client.rest.dto.LabelingFeedbackRequest;
import com.dalab.autolabel.client.rest.dto.LabelingFeedbackResponse;
import com.dalab.autolabel.client.rest.dto.LabelingJobRequest;
import com.dalab.autolabel.client.rest.dto.LabelingJobResponse;
import com.dalab.autolabel.client.rest.dto.LabelingJobStatusResponse;
import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.llm.client.ILLMClient;
import com.dalab.autolabel.llm.client.LLMClientFactory;
import com.dalab.autolabel.llm.model.LabelSuggestion;

/**
 * Core auto-labeling service that orchestrates the LLM-powered labeling workflow.
 * Handles job creation, execution, feedback processing, and active learning.
 */
@Service
public class AutoLabelingService {

    private static final Logger log = LoggerFactory.getLogger(AutoLabelingService.class);

    private final LLMClientFactory llmClientFactory;
    // TODO: Add repositories and other services when implemented
    // private final LabelingJobRepository labelingJobRepository;
    // private final FeedbackRepository feedbackRepository;
    // private final CatalogServiceClient catalogServiceClient;

    // Global ML configuration (can be updated via config API)
    private MLConfigRequest globalMlConfig;

    @Autowired
    public AutoLabelingService(LLMClientFactory llmClientFactory) {
        this.llmClientFactory = llmClientFactory;
    }

    /**
     * Creates and processes a labeling job for one or more assets.
     *
     * @param request The labeling job request containing scope and configuration
     * @return The labeling job response with job status
     */
    public LabelingJobResponse createLabelingJob(LabelingJobRequest request) {
        log.info("Creating labeling job: {}", request.getJobName());

        long startTime = System.currentTimeMillis();
        String jobId = UUID.randomUUID().toString();
        
        try {
            // Validate the request
            validateLabelingRequest(request);

            // Get ML configuration (use override or global default)
            MLConfigRequest mlConfig = request.getOverrideMlConfig() != null 
                ? request.getOverrideMlConfig() 
                : globalMlConfig;

            if (mlConfig == null) {
                throw new IllegalArgumentException("No ML configuration available");
            }

            // Get the appropriate LLM client
            ILLMClient llmClient = llmClientFactory.getClient(mlConfig);

            // Get assets to process based on scope
            List<String> assetIds = getAssetsFromScope(request.getScope());
            
            if (assetIds.isEmpty()) {
                return LabelingJobResponse.builder()
                        .jobId(jobId)
                        .status("COMPLETED")
                        .submittedAt(LocalDateTime.now())
                        .createdAt(LocalDateTime.now())
                        .completedAt(LocalDateTime.now())
                        .processingTimeMs(System.currentTimeMillis() - startTime)
                        .message("No assets found matching the specified scope")
                        .build();
            }

            // For single asset, process immediately
            if (assetIds.size() == 1) {
                String assetId = assetIds.get(0);
                
                // Get asset content for LLM processing
                String assetContent = getAssetContent(assetId);
                
                // Get label suggestions from LLM
                List<LabelSuggestion> suggestions = llmClient.suggestLabelsWithConfidence(assetContent, mlConfig);
                
                // Filter suggestions based on confidence thresholds
                List<LabelSuggestion> filteredSuggestions = filterSuggestionsByConfidence(suggestions, mlConfig);
                
                return LabelingJobResponse.builder()
                        .jobId(jobId)
                        .assetId(assetId)
                        .status("COMPLETED")
                        .submittedAt(LocalDateTime.now())
                        .createdAt(LocalDateTime.now())
                        .completedAt(LocalDateTime.now())
                        .processingTimeMs(System.currentTimeMillis() - startTime)
                        .message("Labeling completed successfully")
                        .suggestions(convertToLabelSuggestionDTOs(filteredSuggestions))
                        .build();
            } else {
                // For multiple assets, return job submitted status
                // TODO: Implement async processing for large batches
                return LabelingJobResponse.builder()
                        .jobId(jobId)
                        .status("SUBMITTED")
                        .submittedAt(LocalDateTime.now())
                        .createdAt(LocalDateTime.now())
                        .message("Job submitted for processing " + assetIds.size() + " assets")
                        .build();
            }

        } catch (Exception e) {
            log.error("Failed to create labeling job {}: {}", request.getJobName(), e.getMessage(), e);
            
            return LabelingJobResponse.builder()
                    .jobId(jobId)
                    .status("FAILED")
                    .submittedAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .completedAt(LocalDateTime.now())
                    .processingTimeMs(System.currentTimeMillis() - startTime)
                    .errorMessage("Failed to process labeling job: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Processes multiple labeling jobs in batch for efficiency.
     *
     * @param jobRequests List of labeling job requests
     * @return List of labeling job responses
     */
    public List<LabelingJobResponse> createBatchLabelingJobs(List<LabelingJobRequest> jobRequests) {
        log.info("Processing batch of {} labeling jobs", jobRequests.size());

        List<LabelingJobResponse> allResponses = new ArrayList<>();

        // Group requests by ML configuration to process efficiently
        Map<MLConfigRequest, List<LabelingJobRequest>> configGroups = jobRequests.stream()
                .collect(Collectors.groupingBy(request -> 
                    request.getOverrideMlConfig() != null ? request.getOverrideMlConfig() : globalMlConfig));

        for (Map.Entry<MLConfigRequest, List<LabelingJobRequest>> entry : configGroups.entrySet()) {
            MLConfigRequest mlConfig = entry.getKey();
            List<LabelingJobRequest> requests = entry.getValue();

            try {
                ILLMClient llmClient = llmClientFactory.getClient(mlConfig);

                for (LabelingJobRequest request : requests) {
                    try {
                        LabelingJobResponse response = createLabelingJob(request);
                        allResponses.add(response);
                    } catch (Exception e) {
                        log.error("Failed to process job {}: {}", request.getJobName(), e.getMessage(), e);
                        
                        LabelingJobResponse errorResponse = LabelingJobResponse.builder()
                                .jobId(UUID.randomUUID().toString())
                                .status("FAILED")
                                .submittedAt(LocalDateTime.now())
                                .createdAt(LocalDateTime.now())
                                .completedAt(LocalDateTime.now())
                                .errorMessage("Job processing failed: " + e.getMessage())
                                .build();
                        allResponses.add(errorResponse);
                    }
                }

            } catch (Exception e) {
                log.error("Failed to process batch with ML config {}: {}", mlConfig.getProviderType(), e.getMessage(), e);
                
                // Create error responses for all requests in this batch
                for (LabelingJobRequest request : requests) {
                    LabelingJobResponse errorResponse = LabelingJobResponse.builder()
                            .jobId(UUID.randomUUID().toString())
                            .status("FAILED")
                            .submittedAt(LocalDateTime.now())
                            .createdAt(LocalDateTime.now())
                            .completedAt(LocalDateTime.now())
                            .errorMessage("Batch processing failed: " + e.getMessage())
                            .build();
                    allResponses.add(errorResponse);
                }
            }
        }

        return allResponses;
    }

    /**
     * Processes feedback for active learning and model improvement.
     *
     * @param feedback The feedback request containing user corrections
     * @return The feedback response
     */
    public LabelingFeedbackResponse processFeedback(LabelingFeedbackRequest feedback) {
        log.info("Processing feedback for asset: {}", feedback.getAssetId());

        try {
            // TODO: Store feedback in database for active learning
            // feedbackRepository.save(LabelingFeedbackEntity.fromDTO(feedback));

            // TODO: Update asset labels via catalog service
            // if (feedback.getCorrectedLabels() != null) {
            //     catalogServiceClient.updateAssetLabels(feedback.getAssetId(), feedback.getCorrectedLabels());
            // }

            // TODO: Trigger model retraining if enough feedback accumulated
            // checkAndTriggerActivelearning();

            return LabelingFeedbackResponse.builder()
                    .feedbackId(UUID.randomUUID().toString())
                    .assetId(feedback.getAssetId())
                    .status("PROCESSED")
                    .message("Feedback processed successfully")
                    .processedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to process feedback for asset {}: {}", feedback.getAssetId(), e.getMessage(), e);
            
            return LabelingFeedbackResponse.builder()
                    .feedbackId(UUID.randomUUID().toString())
                    .assetId(feedback.getAssetId())
                    .status("FAILED")
                    .message("Failed to process feedback: " + e.getMessage())
                    .processedAt(LocalDateTime.now())
                    .build();
        }
    }

    /**
     * Updates ML configuration and validates it.
     *
     * @param mlConfig The new ML configuration
     * @return true if configuration is valid and updated, false otherwise
     */
    public boolean updateMLConfiguration(MLConfigRequest mlConfig) {
        log.info("Updating ML configuration for provider: {}", mlConfig.getProviderType());

        try {
            // Validate configuration
            boolean isValid = llmClientFactory.validateConfiguration(mlConfig);
            if (!isValid) {
                log.warn("ML configuration validation failed for provider: {}", mlConfig.getProviderType());
                return false;
            }

            // Test connection
            boolean connectionOk = llmClientFactory.testConnection(mlConfig);
            if (!connectionOk) {
                log.warn("ML configuration connection test failed for provider: {}", mlConfig.getProviderType());
                return false;
            }

            // TODO: Store configuration in database
            // configurationRepository.save(mlConfig);

            log.info("ML configuration updated successfully for provider: {}", mlConfig.getProviderType());
            return true;

        } catch (Exception e) {
            log.error("Failed to update ML configuration: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Gets the status of a labeling job.
     *
     * @param jobId The job ID
     * @return The job status response
     */
    public LabelingJobStatusResponse getJobStatus(UUID jobId) {
        log.debug("Getting status for job: {}", jobId);

        // TODO: Implement job status tracking in database
        // For now, return a mock response
        return LabelingJobStatusResponse.builder()
                .jobId(jobId.toString())
                .status("COMPLETED")
                .progressPercentage(100.0)
                .startedAt(LocalDateTime.now().minusMinutes(5))
                .completedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Gets all available LLM providers and their capabilities.
     *
     * @return Map of provider capabilities
     */
    public Map<String, Map<String, Object>> getProviderCapabilities() {
        return llmClientFactory.getAllProviderCapabilities();
    }

    // Private helper methods

    private void validateLabelingRequest(LabelingJobRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Labeling request cannot be null");
        }
        if (request.getJobName() == null || request.getJobName().trim().isEmpty()) {
            throw new IllegalArgumentException("Job name cannot be null or empty");
        }
        if (request.getScope() == null) {
            throw new IllegalArgumentException("Labeling scope cannot be null");
        }
        
        // Validate that at least one asset selection method is provided
        if ((request.getScope().getAssetIds() == null || request.getScope().getAssetIds().isEmpty()) &&
            request.getScope().getCloudConnectionId() == null &&
            (request.getScope().getAssetCriteria() == null || request.getScope().getAssetCriteria().isEmpty()) &&
            request.getScope().getAssetGroupId() == null) {
            throw new IllegalArgumentException("At least one asset selection method must be provided in scope");
        }
    }

    private String prepareAssetContent(LabelingJobRequest request) {
        // This method is no longer used with the new DTO structure
        // Asset content is now retrieved per asset ID via getAssetContent()
        return "Asset content preparation moved to getAssetContent() method";
    }

    private List<LabelSuggestion> filterSuggestionsByConfidence(List<LabelSuggestion> suggestions, MLConfigRequest mlConfig) {
        if (mlConfig.getConfidenceConfig() == null || mlConfig.getConfidenceConfig().getMinThreshold() == null) {
            return suggestions; // No filtering
        }

        double minThreshold = mlConfig.getConfidenceConfig().getMinThreshold();
        
        return suggestions.stream()
                .filter(suggestion -> suggestion.getConfidence() != null && suggestion.getConfidence() >= minThreshold)
                .collect(Collectors.toList());
    }

    /**
     * Get list of asset IDs from the labeling scope.
     */
    private List<String> getAssetsFromScope(LabelingJobRequest.LabelingScope scope) {
        List<String> assetIds = new ArrayList<>();
        
        if (scope.getAssetIds() != null && !scope.getAssetIds().isEmpty()) {
            assetIds.addAll(scope.getAssetIds());
        }
        
        // TODO: Implement other scope types
        // if (scope.getCloudConnectionId() != null) {
        //     assetIds.addAll(assetCatalogClient.getAssetsByConnectionId(scope.getCloudConnectionId()));
        // }
        // if (scope.getAssetCriteria() != null) {
        //     assetIds.addAll(assetCatalogClient.getAssetsByCriteria(scope.getAssetCriteria()));
        // }
        
        return assetIds;
    }

    /**
     * Get asset content for LLM processing.
     */
    private String getAssetContent(String assetId) {
        // TODO: Implement actual asset content retrieval
        // For now return a placeholder
        return "Asset content for " + assetId + " - metadata, schema, and sample data would go here";
    }

    /**
     * Convert LLM label suggestions to DTOs.
     */
    private List<LabelingJobResponse.LabelSuggestionDTO> convertToLabelSuggestionDTOs(List<LabelSuggestion> suggestions) {
        return suggestions.stream()
                .map(suggestion -> LabelingJobResponse.LabelSuggestionDTO.builder()
                        .labelName(suggestion.getLabel())
                        .confidence(suggestion.getConfidence())
                        .reasoning(suggestion.getReasoning())
                        .category(suggestion.getCategory())
                        .build())
                .collect(Collectors.toList());
    }
} 