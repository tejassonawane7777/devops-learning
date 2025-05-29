package com.dalab.autolabel.client.rest.dto;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Response DTO after submitting labeling feedback.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabelingFeedbackResponse {

    private String feedbackId; // A unique ID for this feedback submission
    private String assetId;
    private String status; // e.g., "RECEIVED", "PROCESSED", "ERROR"
    private String message;
    private LocalDateTime receivedAt;

} 