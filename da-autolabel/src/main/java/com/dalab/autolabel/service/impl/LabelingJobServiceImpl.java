package com.dalab.autolabel.service.impl;

import com.dalab.autolabel.client.dto.AssetIdentifier;
import com.dalab.autolabel.client.feign.AssetCatalogClient;
import com.dalab.autolabel.client.rest.dto.*;
import com.dalab.autolabel.entity.LabelingFeedbackEntity;
import com.dalab.autolabel.entity.LabelingJobEntity;
import com.dalab.autolabel.exception.AutoLabelingException;
import com.dalab.autolabel.mapper.LabelingJobMapper;
import com.dalab.autolabel.repository.LabelingFeedbackRepository;
import com.dalab.autolabel.repository.LabelingJobRepository;
import com.dalab.autolabel.service.IMLConfigService;
import com.dalab.autolabel.service.ILabelingJobService;
import com.dalab.autolabel.service.ILLMIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class LabelingJobServiceImpl implements ILabelingJobService {

    private final IMLConfigService mlConfigService;
    private final LabelingJobRepository labelingJobRepository;
    private final LabelingFeedbackRepository labelingFeedbackRepository;
    private final LabelingJobMapper labelingJobMapper;
    private final AssetCatalogClient assetCatalogClient;
    private final ILLMIntegrationService llmIntegrationService;

    @Override
    @Transactional
    public LabelingJobResponse submitLabelingJob(LabelingJobRequest request) throws AutoLabelingException {
        log.info("Received request to submit labeling job: {}", request.getJobName());

        MLConfigRequest currentMlConfig = request.getOverrideMlConfig() != null ?
                request.getOverrideMlConfig() :
                mlConfigService.getMlConfig();

        if (currentMlConfig == null) {
            log.error("ML configuration not found. Cannot submit labeling job.");
            throw new AutoLabelingException("Auto-labeling ML configuration is not set. Please configure it via PUT /api/v1/labeling/config/ml.");
        }
        if (currentMlConfig.getProviderType() == null && !"MOCK".equalsIgnoreCase(currentMlConfig.getModelName())) {
             log.warn("MLConfig.providerType is null for job '{}'. LLMIntegrationService might default to mock.", request.getJobName());
        }

        String jobId = UUID.randomUUID().toString();
        LocalDateTime submittedAt = LocalDateTime.now();

        LabelingJobEntity jobEntity = LabelingJobEntity.builder()
                .jobId(jobId)
                .jobName(request.getJobName())
                .status(LabelingJobEntity.JobStatus.SUBMITTED)
                .submittedAt(submittedAt)
                .lastUpdatedAt(submittedAt)
                .scope(request.getScope())
                .effectiveMlConfig(currentMlConfig)
                .totalAssetsToProcess(0)
                .assetsProcessed(0)
                .assetsSuccessfullyLabeled(0)
                .assetsFailed(0)
                .progressPercentage(0.0)
                .errorMessages(new ArrayList<>())
                .build();
        labelingJobRepository.save(jobEntity);

        log.info("Labeling job {} submitted successfully. Job ID: {}", request.getJobName(), jobId);
        processLabelingJobAsync(jobId, request.getJobName(), request.getScope(), currentMlConfig);

        return LabelingJobResponse.builder()
                .jobId(jobId)
                .status("SUBMITTED")
                .submittedAt(submittedAt)
                .message("Labeling job '" + request.getJobName() + "' submitted successfully.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public LabelingJobStatusResponse getJobStatus(String jobId) {
        log.debug("Fetching status for job ID: {}", jobId);
        return labelingJobRepository.findById(jobId)
                .map(labelingJobMapper::toStatusResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public LabelingJobListResponse listJobs(Pageable pageable) {
        log.debug("Fetching list of jobs with pagination: {}", pageable);
        Page<LabelingJobEntity> jobPage = labelingJobRepository.findAll(pageable);
        return labelingJobMapper.toJobListResponse(jobPage);
    }

    @Async
    @Transactional
    public void processLabelingJobAsync(String jobId, String jobName, LabelingJobRequest.LabelingScope scope, MLConfigRequest mlConfig) {
        log.info("[Job ID: {}] Starting asynchronous processing for job: {}", jobId, jobName);
        updateJobStatus(jobId, LabelingJobEntity.JobStatus.PREPARING_DATA, "Fetching asset list...", null, null, null, null, 0.05);

        List<AssetIdentifier> targetAssets;
        try {
            targetAssets = resolveAssetIdentifiers(scope);
        } catch (Exception e) {
            log.error("[Job ID: {}] Failed to resolve asset identifiers: {}", jobId, e.getMessage(), e);
            updateJobStatus(jobId, LabelingJobEntity.JobStatus.FAILED, "Failed to resolve asset scope.", 0,0,0,0, 1.0);
            labelingJobRepository.findById(jobId).ifPresent(job -> job.setCompletedAt(LocalDateTime.now()));
            return;
        }

        if (targetAssets.isEmpty()) {
            log.warn("[Job ID: {}] No assets found for the given scope.", jobId);
            updateJobStatus(jobId, LabelingJobEntity.JobStatus.FAILED, "No assets found for the given scope.", 0, 0, 0, 0, 1.0);
            labelingJobRepository.findById(jobId).ifPresent(job -> job.setCompletedAt(LocalDateTime.now()));
            return;
        }
        updateJobStatus(jobId, null, "Identified " + targetAssets.size() + " assets for labeling.", targetAssets.size(), 0, 0, 0, 0.1);
        labelingJobRepository.findById(jobId).ifPresent(job -> job.setStartedAt(LocalDateTime.now()));

        int processed = 0;
        int succeeded = 0;
        int failed = 0;

        for (AssetIdentifier asset : targetAssets) {
            String assetId = asset.getAssetId();
            try {
                log.info("[Job ID: {}] Processing asset: {}", jobId, assetId);
                updateJobStatus(jobId, LabelingJobEntity.JobStatus.CALLING_LLM, "Processing asset: " + assetId, null, null, null, null, 0.1 + (0.8 * ((double)processed / targetAssets.size())));

                String assetTechnicalMetadata = "";
                try {
                    assetTechnicalMetadata = "This is a mock technical metadata for asset " + assetId + ". Contains keywords: PII, financial, sensitive data.";
                    log.info("[Job ID: {}] Mock fetched technical metadata for asset {}: {}", jobId, assetId, assetTechnicalMetadata.substring(0, Math.min(assetTechnicalMetadata.length(), 100)));
                } catch (Exception e) {
                    log.warn("[Job ID: {}] Could not fetch technical metadata for asset {}. Proceeding with empty metadata. Error: {}", jobId, assetId, e.getMessage());
                }

                List<String> suggestedLabels = llmIntegrationService.suggestLabelsForAsset(assetTechnicalMetadata, mlConfig);
                log.info("[Job ID: {}] LLM suggested labels for {}: {}", jobId, assetId, suggestedLabels);

                log.info("[Job ID: {}] Mock applying labels {} for asset: {}", jobId, suggestedLabels, assetId);
                succeeded++;

            } catch (InterruptedException e) {
                log.warn("[Job ID: {}] Processing for asset {} interrupted.", jobId, assetId);
                Thread.currentThread().interrupt();
                failed++;
                addErrorMessageToJob(jobId, "Processing interrupted for asset " + assetId);
            } catch (Exception e) {
                log.error("[Job ID: {}] Error processing asset {}: {}", jobId, assetId, e.getMessage(), e);
                failed++;
                addErrorMessageToJob(jobId, "Failed to process asset " + assetId + ": " + e.getMessage());
            }
            processed++;
            updateJobStatus(jobId, null, "Processed asset: " + assetId, null, processed, succeeded, failed, 0.1 + (0.8 * ((double)processed / targetAssets.size())));
        }

        LabelingJobEntity.JobStatus finalStatus = failed == 0 ? LabelingJobEntity.JobStatus.COMPLETED : (succeeded > 0 ? LabelingJobEntity.JobStatus.PARTIALLY_COMPLETED : LabelingJobEntity.JobStatus.FAILED);
        String finalMessage = String.format("Job %s. Total: %d, Succeeded: %d, Failed: %d.",
                finalStatus.name().toLowerCase(), targetAssets.size(), succeeded, failed);
        updateJobStatus(jobId, finalStatus, finalMessage, null, processed, succeeded, failed, 1.0);
        labelingJobRepository.findById(jobId).ifPresent(job -> job.setCompletedAt(LocalDateTime.now()));
        log.info("[Job ID: {}] Labeling job processing finished with status: {}. Message: {}", jobId, finalStatus, finalMessage);
    }

    private void updateJobStatus(String jobId, LabelingJobEntity.JobStatus status, String stageDescription,
                                 Integer totalAssets, Integer processedAssets,
                                 Integer succeededAssets, Integer failedAssets, Double progress) {
        labelingJobRepository.findById(jobId).ifPresent(job -> {
            if (status != null) job.setStatus(status);
            if (stageDescription != null) job.setCurrentStageDescription(stageDescription);
            if (totalAssets != null) job.setTotalAssetsToProcess(totalAssets);
            if (processedAssets != null) job.setAssetsProcessed(processedAssets);
            if (succeededAssets != null) job.setAssetsSuccessfullyLabeled(succeededAssets);
            if (failedAssets != null) job.setAssetsFailed(failedAssets);
            if (progress != null) job.setProgressPercentage(progress);
            job.setLastUpdatedAt(LocalDateTime.now());
            labelingJobRepository.save(job);
            log.debug("[Job ID: {}] Status updated: {}", jobId, job);
        });
    }

    private void addErrorMessageToJob(String jobId, String errorMessage) {
        labelingJobRepository.findById(jobId).ifPresent(job -> {
            if(job.getErrorMessages() == null) job.setErrorMessages(new ArrayList<>());
            job.getErrorMessages().add(errorMessage);
            labelingJobRepository.save(job);
        });
    }

    @Override
    @Transactional
    public LabelingFeedbackResponse processLabelingFeedback(LabelingFeedbackRequest request) throws AutoLabelingException {
        log.info("Received labeling feedback for asset ID: {}, job ID: {}", request.getAssetId(), request.getLabelingJobId());

        if (request.getFeedbackItems() == null || request.getFeedbackItems().isEmpty()) {
            log.warn("Labeling feedback request for asset {} is empty.", request.getAssetId());
            throw new AutoLabelingException("Feedback items cannot be empty.");
        }

        String feedbackId = UUID.randomUUID().toString();
        LabelingFeedbackEntity feedbackEntity = LabelingFeedbackEntity.builder()
                .feedbackId(feedbackId)
                .assetId(request.getAssetId())
                .labelingJobId(request.getLabelingJobId())
                .feedbackItems(request.getFeedbackItems())
                .userId(request.getUserId())
                .additionalContext(request.getAdditionalContext())
                .receivedAt(LocalDateTime.now())
                .processingStatus("RECEIVED")
                .build();
        labelingFeedbackRepository.save(feedbackEntity);

        for (LabelingFeedbackRequest.FeedbackItem item : request.getFeedbackItems()) {
            try {
                switch (item.getType()) {
                    case CONFIRMED:
                        log.info("[Feedback ID: {}] Asset: {}, Label '{}' confirmed. (Mock catalog update)", feedbackId, request.getAssetId(), item.getSuggestedLabel());
                        break;
                    case CORRECTED:
                        log.info("[Feedback ID: {}] Asset: {}, Label '{}' corrected to '{}'. (Mock catalog update)",
                                feedbackId, request.getAssetId(), item.getSuggestedLabel(), item.getCorrectedLabel());
                        break;
                    case REJECTED:
                        log.info("[Feedback ID: {}] Asset: {}, Label '{}' rejected. (Mock catalog update)", feedbackId, request.getAssetId(), item.getSuggestedLabel());
                        break;
                    case FLAGGED:
                        log.info("[Feedback ID: {}] Asset: {}, Label '{}' flagged for review.", feedbackId, request.getAssetId(), item.getSuggestedLabel());
                        break;
                }
            } catch (Exception e) {
                log.error("[Feedback ID: {}] Error processing feedback item for asset {}: {} - {}", feedbackId, request.getAssetId(), item, e.getMessage(), e);
            }
        }

        feedbackEntity.setProcessingStatus("PROCESSED");
        feedbackEntity.setProcessedAt(LocalDateTime.now());
        labelingFeedbackRepository.save(feedbackEntity);

        return LabelingFeedbackResponse.builder()
                .feedbackId(feedbackId)
                .assetId(request.getAssetId())
                .status(feedbackEntity.getProcessingStatus())
                .message("Feedback processed successfully.")
                .receivedAt(feedbackEntity.getReceivedAt())
                .build();
    }

    private List<AssetIdentifier> resolveAssetIdentifiers(LabelingJobRequest.LabelingScope scope) throws AutoLabelingException {
        if (scope == null) return List.of();

        List<AssetIdentifier> assets = new ArrayList<>();
        if (scope.getAssetIds() != null && !scope.getAssetIds().isEmpty()) {
            assets.addAll(scope.getAssetIds().stream().map(id -> AssetIdentifier.builder().assetId(id).build()).collect(Collectors.toList()));
        }
        
        if (assets.isEmpty() && scope.getCloudConnectionId() != null) {
            log.warn("Mocking asset resolution for cloudConnectionId: {}", scope.getCloudConnectionId());
            assets.add(AssetIdentifier.builder().assetId("conn-" + scope.getCloudConnectionId() + "-asset1").provider("MOCK_CLOUD").build());
            assets.add(AssetIdentifier.builder().assetId("conn-" + scope.getCloudConnectionId() + "-asset2").provider("MOCK_CLOUD").build());
        }

        if (assets.isEmpty()){
            log.warn("No asset resolution strategy matched for scope, returning generic mock assets.");
            return List.of(AssetIdentifier.builder().assetId("mock-global-asset-001").build(), AssetIdentifier.builder().assetId("mock-global-asset-002").build());
        }
        return assets.stream().distinct().collect(Collectors.toList());
    }
} 