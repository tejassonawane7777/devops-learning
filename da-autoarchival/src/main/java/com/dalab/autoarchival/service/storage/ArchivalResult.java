package com.dalab.autoarchival.service.storage;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of an archival operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalResult {
    
    private UUID assetId;
    private String operationId;
    private String sourceLocation;
    private String archivedLocation;
    private String targetTier;
    private OperationStatus status;
    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private Long dataSizeBytes;
    private Map<String, String> metadata;
    private String errorMessage;
    private Double estimatedMonthlySavings;
} 