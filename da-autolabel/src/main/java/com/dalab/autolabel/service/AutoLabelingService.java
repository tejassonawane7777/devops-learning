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
import com.dalab.autolabel.llm.model.LLMResponse;
import com.dalab.autolabel.llm.model.LabelSuggestion;
import com.dalab.autolabel.security.SecurityUtils;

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

    @Autowired
    public AutoLabelingService(LLMClientFactory llmClientFactory) {
        this.llmClientFactory = llmClientFactory;
    }

    /**
     * Creates and executes a labeling job for a single asset.
     *
     * @param request The labeling job request containing asset metadata and configuration
     * @return The labeling job response with suggested labels
     */
    public LabelingJobResponse createLabelingJob(LabelingJobRequest request) {
        log.info("Creating labeling job for asset: {}", request.getAssetId());

        try {
            // Validate the request
            validateLabelingRequest(request);

            // Get the appropriate LLM client
            ILLMClient llmClient = llmClientFactory.getClient(request.getMlConfig());

            // Prepare asset content for LLM processing
            String assetContent = prepareAssetContent(request);

            // Get label suggestions from LLM
            List<LabelSuggestion> suggestions = llmClient.suggestLabelsWithConfidence(assetContent, request.getMlConfig());

            // Filter suggestions based on confidence thresholds
            List<LabelSuggestion> filteredSuggestions = filterSuggestionsByConfidence(suggestions, request.getMlConfig());

            // Create response
            return LabelingJobResponse.builder()
                    .jobId(UUID.randomUUID())
                    .assetId(request.getAssetId())
                    .status("COMPLETED")
                    .suggestions(convertToLabelSuggestionDTOs(filteredSuggestions))
                    .processingTimeMs(System.currentTimeMillis() - System.currentTimeMillis()) // TODO: Measure actual time
                    .createdAt(LocalDateTime.now())
                    .completedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to create labeling job for asset {}: {}", request.getAssetId(), e.getMessage(), e);
            
            return LabelingJobResponse.builder()
                    .jobId(UUID.randomUUID())
                    .assetId(request.getAssetId())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .createdAt(LocalDateTime.now())
                    .build();
        }
    }

    /**
     * Processes multiple assets in batch for efficient labeling.
     *
     * @param requests List of labeling job requests
     * @return List of labeling job responses
     */
    public List<LabelingJobResponse> createBatchLabelingJobs(List<LabelingJobRequest> requests) {
        log.info("Creating batch labeling jobs for {} assets", requests.size());

        if (requests.isEmpty()) {
            return new ArrayList<>();
        }

        // Group requests by ML configuration for efficient processing
        Map<MLConfigRequest, List<LabelingJobRequest>> groupedRequests = requests.stream()
                .collect(Collectors.groupingBy(LabelingJobRequest::getMlConfig));

        List<LabelingJobResponse> allResponses = new ArrayList<>();

        for (Map.Entry<MLConfigRequest, List<LabelingJobRequest>> entry : groupedRequests.entrySet()) {
            MLConfigRequest mlConfig = entry.getKey();
            List<LabelingJobRequest> jobRequests = entry.getValue();

            try {
                ILLMClient llmClient = llmClientFactory.getClient(mlConfig);
                
                // Prepare batch content
                List<String> assetContents = jobRequests.stream()
                        .map(this::prepareAssetContent)
                        .collect(Collectors.toList());

                // Process batch
                List<LLMResponse> llmResponses = llmClient.batchSuggestLabels(assetContents, mlConfig);

                // Convert to job responses
                for (int i = 0; i < jobRequests.size(); i++) {
                    LabelingJobRequest request = jobRequests.get(i);
                    LLMResponse llmResponse = i < llmResponses.size() ? llmResponses.get(i) : null;

                    LabelingJobResponse response = createResponseFromLLMResponse(request, llmResponse);
                    allResponses.add(response);
                }

            } catch (Exception e) {
                log.error("Failed to process batch with ML config {}: {}", mlConfig.getProviderType(), e.getMessage(), e);
                
                // Create error responses for all requests in this batch
                for (LabelingJobRequest request : jobRequests) {
                    LabelingJobResponse errorResponse = LabelingJobResponse.builder()
                            .jobId(UUID.randomUUID())
                            .assetId(request.getAssetId())
                            .status("FAILED")
                            .errorMessage("Batch processing failed: " + e.getMessage())
                            .createdAt(LocalDateTime.now())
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
            UUID userId = SecurityUtils.getAuthenticatedUserId();
            
            // TODO: Store feedback in database for active learning
            // feedbackRepository.save(createFeedbackEntity(feedback, userId));

            // TODO: Update asset labels in catalog service if approved
            // if (feedback.getApprovedLabels() != null && !feedback.getApprovedLabels().isEmpty()) {
            //     catalogServiceClient.updateAssetLabels(feedback.getAssetId(), feedback.getApprovedLabels());
            // }

            // TODO: Trigger model retraining if enough feedback accumulated
            // checkAndTriggerActivelearning();

            return LabelingFeedbackResponse.builder()
                    .feedbackId(UUID.randomUUID())
                    .assetId(feedback.getAssetId())
                    .status("PROCESSED")
                    .message("Feedback processed successfully")
                    .processedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to process feedback for asset {}: {}", feedback.getAssetId(), e.getMessage(), e);
            
            return LabelingFeedbackResponse.builder()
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
                .jobId(jobId)
                .status("COMPLETED")
                .progress(100)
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
        if (request.getAssetId() == null) {
            throw new IllegalArgumentException("Asset ID cannot be null");
        }
        if (request.getMlConfig() == null) {
            throw new IllegalArgumentException("ML configuration cannot be null");
        }
    }

    private String prepareAssetContent(LabelingJobRequest request) {
        StringBuilder content = new StringBuilder();
        
        // Add asset metadata
        if (request.getAssetMetadata() != null) {
            content.append("Asset Metadata:\n");
            for (Map.Entry<String, Object> entry : request.getAssetMetadata().entrySet()) {
                content.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }

        // Add schema information if available
        if (request.getSchemaInfo() != null) {
            content.append("\nSchema Information:\n");
            content.append(request.getSchemaInfo());
        }

        // Add data samples if available
        if (request.getDataSamples() != null && !request.getDataSamples().isEmpty()) {
            content.append("\nData Samples:\n");
            for (String sample : request.getDataSamples()) {
                content.append("- ").append(sample).append("\n");
            }
        }

        return content.toString();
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

    private List<LabelingJobRequest.LabelSuggestionDTO> convertToLabelSuggestionDTOs(List<LabelSuggestion> suggestions) {
        return suggestions.stream()
                .map(suggestion -> LabelingJobRequest.LabelSuggestionDTO.builder()
                        .label(suggestion.getLabel())
                        .confidence(suggestion.getConfidence())
                        .reasoning(suggestion.getReasoning())
                        .category(suggestion.getCategory())
                        .build())
                .collect(Collectors.toList());
    }

    private LabelingJobResponse createResponseFromLLMResponse(LabelingJobRequest request, LLMResponse llmResponse) {
        if (llmResponse == null || !llmResponse.getSuccessful()) {
            return LabelingJobResponse.builder()
                    .jobId(UUID.randomUUID())
                    .assetId(request.getAssetId())
                    .status("FAILED")
                    .errorMessage(llmResponse != null ? llmResponse.getErrorMessage() : "No response from LLM")
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        List<LabelSuggestion> filteredSuggestions = filterSuggestionsByConfidence(
                llmResponse.getSuggestions(), request.getMlConfig());

        return LabelingJobResponse.builder()
                .jobId(UUID.randomUUID())
                .assetId(request.getAssetId())
                .status("COMPLETED")
                .suggestions(convertToLabelSuggestionDTOs(filteredSuggestions))
                .processingTimeMs(llmResponse.getProcessingTimeMs())
                .createdAt(llmResponse.getTimestamp())
                .completedAt(llmResponse.getTimestamp())
                .build();
    }
} 