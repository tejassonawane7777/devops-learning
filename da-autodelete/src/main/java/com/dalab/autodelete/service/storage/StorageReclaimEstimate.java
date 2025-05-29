package com.dalab.autodelete.service.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Estimate of storage space and cost that would be reclaimed by deletion.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageReclaimEstimate {
    
    private int totalObjects;
    private Long totalSizeBytes;
    private Double totalSizeGB;
    private Double currentMonthlyCost;
    private Double reclaimedMonthlySavings;
    private String currency;
    private String region;
    private String storageClass;
} 