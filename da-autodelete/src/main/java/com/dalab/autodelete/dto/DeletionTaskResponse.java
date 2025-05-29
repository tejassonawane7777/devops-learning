package com.dalab.autodelete.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO representing the response after submitting a deletion task.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionTaskResponse {
    private String taskId;
    private String taskName;
    private String status; // e.g., PENDING_APPROVAL, SUBMITTED, FAILED_VALIDATION
    private LocalDateTime submittedAt;
    private String message; // Any relevant message, e.g., reason for validation failure
} 