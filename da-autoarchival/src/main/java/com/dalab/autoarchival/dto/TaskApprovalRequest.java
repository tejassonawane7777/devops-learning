package com.dalab.autoarchival.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.Size;

/**
 * DTO for providing comments during task approval or rejection.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskApprovalRequest {
    @Size(max = 1000, message = "Comments cannot exceed 1000 characters")
    private String comments;
    // Add approver/rejector userID if needed, though it can be derived from security context
} 