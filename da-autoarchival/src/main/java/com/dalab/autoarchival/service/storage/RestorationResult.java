package com.dalab.autoarchival.service.storage;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of a restoration operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestorationResult {
    
    private UUID assetId;
    private String operationId;
    private String archivedLocation;
    private String restoredLocation;
    private String targetTier;
    private OperationStatus status;
    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private LocalDateTime expiresAt; // For temporary restoration
    private Long dataSizeBytes;
    private String errorMessage;
    private Double estimatedCost;
} 