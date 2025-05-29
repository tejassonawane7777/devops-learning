package com.dalab.autodelete.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
// import java.util.Map; // If using Map for complex JSON fields

@Entity
@Table(name = "dalab_deletion_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeletionTaskEntity {

    @Id
    private String taskId;

    private String taskName;

    @Enumerated(EnumType.STRING)
    private DeletionStatus status;

    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    private String triggeredBy;
    private String justification;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private DeletionScopeData scope; // Store as JSON

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private DeletionConfigOverrideData overrideConfig; // Store as JSON

    private int totalAssetsInScope;
    private int assetsProcessedSuccessfully;
    private int assetsFailedToProcess;
    private int assetsPendingProcessing;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<AssetDeletionStatusData> assetStatuses; // Store detailed asset status as JSON

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> errorMessages; // Store task-level error messages as JSON
    
    private String approvalComments;
    private String rejectionComments;

    // Static inner classes for JSONB data structures
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DeletionScopeData {
        private List<String> assetIds;
        // Potentially add other criteria here like tags, patterns etc.
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DeletionConfigOverrideData {
        private Boolean softDelete;
        private Long softDeleteRetentionDays;
        private Boolean requireApproval;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AssetDeletionStatusData {
        private String assetId;
        private String assetName; // Optional, for easier reporting
        private String status; // e.g., PENDING, SOFT_DELETED, HARD_DELETED, FAILED
        private String deletionType; // SOFT, HARD
        private String errorMessage;
        private LocalDateTime processedAt;
    }
} 