package com.dalab.autodelete.service.storage;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of a bulk deletion operation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkDeletionResult {
    
    private String bulkOperationId;
    private List<DeletionResult> individualResults;
    private int totalItems;
    private int successfulDeletions;
    private int failedDeletions;
    private DeletionStatus overallStatus;
    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
    private Double totalStorageReclaimed; // In GB
    private Double totalCostSavings; // Monthly savings in USD
} 