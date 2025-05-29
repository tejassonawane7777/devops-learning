package com.dalab.autoarchival.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "dalab_archival_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalTaskEntity {

    @Id
    private String taskId;

    private String taskName;

    @Enumerated(EnumType.STRING)
    private ArchivalStatus status;

    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    private String triggeredBy;
    private String justification;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ArchivalScopeData scope; // Store as JSON

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ArchivalConfigOverrideData overrideConfig; // Store as JSON

    private int totalAssetsInScope;
    private int assetsArchivedSuccessfully;
    private int assetsFailedToArchive;
    private int assetsPendingArchival;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<AssetArchivalStatusData> assetStatuses; // Store as JSON

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> errorMessages; // Store as JSON
    
    private String approvalComments;
    private String rejectionComments;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private RestoreRequestData restoreRequestDetails; // Store restore request as JSON
    private LocalDateTime lastRestoreRequestedAt;
    private String lastRestoreStatus;


    // Static inner classes for JSONB data
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ArchivalScopeData {
        private List<String> assetIds;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ArchivalConfigOverrideData {
        private String targetArchivalTier;
        private Long retentionDays;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AssetArchivalStatusData {
        private String assetId;
        private String assetName;
        private String status; // PENDING, IN_PROGRESS, ARCHIVED, FAILED, RESTORED
        private String archivalLocation;
        private String errorMessage;
        private LocalDateTime archivedAt;
        private LocalDateTime restoredAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RestoreRequestData {
        private String restoreTier;
        private int availabilityDays;
        private String triggeredBy;
        private String justification;
        private LocalDateTime requestedAt;
    }
} 