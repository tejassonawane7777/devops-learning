package com.dalab.autolabel.client.rest.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Response DTO after submitting an auto-labeling job.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabelingJobResponse {

    /**
     * The unique identifier for the submitted labeling job.
     */
    private String jobId;

    /**
     * The asset ID that was processed (for single asset jobs).
     */
    private String assetId;

    /**
     * The current status of the job (e.g., "SUBMITTED", "RUNNING", "COMPLETED", "FAILED").
     */
    private String status;

    /**
     * Timestamp when the job was submitted/created.
     */
    private LocalDateTime submittedAt;

    /**
     * Timestamp when the job was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp when the job was completed.
     */
    private LocalDateTime completedAt;

    /**
     * Processing time in milliseconds.
     */
    private Long processingTimeMs;

    /**
     * A brief message providing more details about the job submission.
     */
    private String message;

    /**
     * Error message if the job failed.
     */
    private String errorMessage;

    /**
     * List of label suggestions with confidence scores.
     */
    private List<LabelSuggestionDTO> suggestions;

    /**
     * DTO for label suggestions.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LabelSuggestionDTO {
        private String labelName;
        private Double confidence;
        private String reasoning;
        private String category;
    }
} 