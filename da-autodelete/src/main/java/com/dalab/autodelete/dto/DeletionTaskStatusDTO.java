package com.dalab.autodelete.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for representing the detailed status of a deletion task.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionTaskStatusDTO {
    private String taskId;
    private String taskName;
    private String status; // PENDING_APPROVAL, APPROVED, REJECTED, SUBMITTED, IN_PROGRESS, COMPLETED, FAILED, PARTIALLY_COMPLETED
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String triggeredBy;
    private String justification;

    private DeletionTaskRequest.DeletionScope scope; // Original scope
    private DeletionTaskRequest.DeletionConfigOverride overrideConfig; // Applied overrides

    private int totalAssetsInScope;
    private int assetsProcessedSuccessfully;
    private int assetsFailedToProcess;
    private int assetsPendingProcessing;

    // Could add a list of individual asset statuses if needed for detailed view
    // private List<AssetDeletionStatus> assetStatuses;

    private String approvalComments;
    private String rejectionComments;
    private List<String> errorMessages;
} 