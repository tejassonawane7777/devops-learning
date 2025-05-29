package com.dalab.autoarchival.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for representing the detailed status of an archival task.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalTaskStatusDTO {
    private String taskId;
    private String taskName;
    private String status; // e.g., SUBMITTED, PENDING_APPROVAL, IN_PROGRESS, COMPLETED, FAILED, PARTIALLY_COMPLETED
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String triggeredBy;
    private String justification;
    private ArchivalTaskRequest.ArchivalScope scope; // The original scope
    private ArchivalTaskRequest.ArchivalConfigOverride overrideConfig; // Original overrides

    private int totalAssetsInScope;
    private int assetsArchivedSuccessfully;
    private int assetsFailedToArchive;
    private int assetsPendingArchival;

    private List<AssetArchivalStatus> assetStatuses; // Status for each asset in the task
    private List<String> errorMessages; // Overall task error messages

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssetArchivalStatus {
        private String assetId;
        private String assetName; // Optional, might need to be fetched from catalog
        private String status; // PENDING, IN_PROGRESS, ARCHIVED, FAILED, RESTORED
        private String archivalLocation; // e.g., S3 URI, Azure Blob URI post-archival
        private String errorMessage; // If archival failed for this asset
        private LocalDateTime archivedAt;
        private LocalDateTime restoredAt;
    }
} 