package com.dalab.autodelete.service.storage;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of a deletion operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionResult {
    
    private UUID assetId;
    private String operationId;
    private String dataLocation;
    private DeletionType deletionType;
    private DeletionStatus status;
    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private Long dataSizeBytes;
    private Map<String, String> metadata;
    private String errorMessage;
    private Double storageSpaceReclaimed; // In GB
    private Double costSavings; // Monthly savings in USD
    private String complianceLevel; // e.g., "GDPR", "HIPAA", "SOX"
} 