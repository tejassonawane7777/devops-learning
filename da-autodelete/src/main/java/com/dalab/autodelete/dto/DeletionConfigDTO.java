package com.dalab.autodelete.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO for representing the auto-deletion configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionConfigDTO {

    private Boolean enabled; // Global enable/disable for auto-deletion
    private boolean softDeleteByDefault; // If true, performs a soft delete (marks as deleted)
    private Long defaultSoftDeleteRetentionDays; // If soft-deleted, how long before permanent deletion (if applicable)
    private boolean requireApprovalForHardDelete; // If manual approval is needed for permanent (hard) deletion
    private boolean requireApprovalForSoftDelete; // If manual approval is needed for soft deletion

    // Could define specific deletion strategies or grace periods per data source type or classification
    // For example: Map<String, DeletionStrategy> deletionStrategies;
    // DeletionStrategy could include things like: immediate, after X days, notify and wait, etc.
    private List<String> notificationEmailsOnError; // Who to notify if deletion task fails critically
} 