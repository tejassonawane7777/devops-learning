package com.dalab.autolabel.client.rest.dto;

import java.time.LocalDateTime;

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
     * The current status of the job (e.g., "SUBMITTED", "RUNNING", "COMPLETED", "FAILED").
     */
    private String status;

    /**
     * Timestamp when the job was submitted.
     */
    private LocalDateTime submittedAt;

    /**
     * A brief message providing more details about the job submission.
     */
    private String message;
} 