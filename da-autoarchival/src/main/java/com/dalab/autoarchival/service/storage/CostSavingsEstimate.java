package com.dalab.autoarchival.service.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cost savings estimate for archival operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostSavingsEstimate {
    
    private String sourceStorageClass;
    private String targetStorageClass;
    private Long dataSizeBytes;
    private Double currentMonthlyCost;
    private Double archivedMonthlyCost;
    private Double monthlySavings;
    private Double savingsPercentage;
    private String currency;
    private String region;
} 