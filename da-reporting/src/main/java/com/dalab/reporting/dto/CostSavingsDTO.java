package com.dalab.reporting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for Cost Savings Dashboard response
 * Provides comprehensive cost analysis and savings opportunities
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostSavingsDTO {

    /**
     * Total cost savings achieved (USD)
     */
    private BigDecimal totalSavings;

    /**
     * Monthly savings rate (USD per month)
     */
    private BigDecimal monthlySavingsRate;

    /**
     * ROI percentage including platform costs
     */
    private Double roiPercentage;

    /**
     * Cost savings breakdown by category
     */
    private CostSavingsBreakdown breakdown;

    /**
     * Savings by cloud provider
     */
    private List<ProviderSavings> providerSavings;

    /**
     * Projected savings pipeline
     */
    private List<SavingsOpportunity> savingsOpportunities;

    /**
     * Historical savings trend (last 12 months)
     */
    private List<SavingsTrendPoint> historicalTrend;

    /**
     * Cost optimization recommendations
     */
    private List<String> recommendations;

    /**
     * Last calculation timestamp
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastCalculated;

    /**
     * Data accuracy indicator
     */
    private String dataAccuracy; // "REAL_TIME", "DAILY", "ESTIMATED"

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CostSavingsBreakdown {
        
        /**
         * Savings from archival operations
         */
        private BigDecimal archivalSavings;
        private Integer archivedAssetsCount;
        private String archivalStorageUsed; // e.g., "2.5 TB"

        /**
         * Savings from deletion operations
         */
        private BigDecimal deletionSavings;
        private Integer deletedAssetsCount;
        private String storageReclaimed; // e.g., "5.2 TB"

        /**
         * Savings from storage tier optimization
         */
        private BigDecimal tierOptimizationSavings;
        private Integer optimizedAssetsCount;

        /**
         * Compute cost reductions
         */
        private BigDecimal computeSavings;
        private Integer decommissionedResources;

        /**
         * Platform operational costs
         */
        private BigDecimal platformCosts;
        private BigDecimal netSavings; // totalSavings - platformCosts
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProviderSavings {
        private String providerName; // "AWS", "GCP", "Azure", "OCI"
        private BigDecimal savings;
        private BigDecimal monthlyRate;
        private String primarySavingsSource; // "ARCHIVAL", "DELETION", "OPTIMIZATION"
        private Double contributionPercentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SavingsOpportunity {
        private String opportunityType; // "ARCHIVAL_CANDIDATE", "DELETION_CANDIDATE", "TIER_OPTIMIZATION"
        private String description;
        private BigDecimal potentialSavings;
        private BigDecimal monthlyImpact;
        private String timeframe; // "IMMEDIATE", "30_DAYS", "90_DAYS"
        private String effortLevel; // "LOW", "MEDIUM", "HIGH"
        private Integer affectedAssets;
        private String providerName;
        private String actionRequired;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SavingsTrendPoint {
        @JsonFormat(pattern = "yyyy-MM")
        private LocalDateTime month;
        private BigDecimal cumulativeSavings;
        private BigDecimal monthlySavings;
        private BigDecimal platformCosts;
        private BigDecimal netSavings;
        private Integer assetsProcessed;
    }
} 