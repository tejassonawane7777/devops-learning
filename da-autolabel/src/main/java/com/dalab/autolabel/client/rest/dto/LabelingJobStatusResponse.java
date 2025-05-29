package com.dalab.autolabel.client.rest.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Response DTO for querying the status of an auto-labeling job.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabelingJobStatusResponse {

    private String jobId;
    private String jobName; // From the original request
    private String status; // e.g., SUBMITTED, PREPARING_DATA, CALLING_LLM, APPLYING_LABELS, COMPLETED, FAILED, PARTIALLY_COMPLETED
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime completedAt;

    private Integer totalAssetsToProcess;
    private Integer assetsProcessed;
    private Integer assetsSuccessfullyLabeled;
    private Integer assetsFailed;

    private String currentStageDescription; // e.g., "Fetching metadata for asset X", "Calling LLM for batch Y"
    private Double progressPercentage; // Overall progress

    private List<String> errorMessages; // List of errors if any occurred

    /**
     * Optional: Link to where detailed results or logs might be found, if applicable.
     */
    private String resultsLink;

    /**
     * Optional: summary of labels applied or suggested if the job is complete or partially complete.
     * Key: Label Name, Value: Count of assets this label was applied to.
     */
    private Map<String, Integer> labelSummary;
} 