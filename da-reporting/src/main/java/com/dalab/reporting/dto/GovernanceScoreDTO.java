package com.dalab.reporting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for Governance Score Dashboard response
 * Provides comprehensive governance metrics and breakdown
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GovernanceScoreDTO {

    /**
     * Overall governance score (0-100)
     * Weighted calculation: Policy Compliance 30%, Data Classification 25%, 
     * Metadata Completeness 25%, Lineage Coverage 20%
     */
    private Double overallScore;

    /**
     * Governance score breakdown by category
     */
    private GovernanceBreakdown breakdown;

    /**
     * Historical trend data (last 30 days)
     */
    private List<GovernanceTrendPoint> historicalTrend;

    /**
     * Top governance issues requiring attention
     */
    private List<GovernanceIssue> topIssues;

    /**
     * Benchmark comparison against industry standards
     */
    private BenchmarkComparison benchmark;

    /**
     * Score improvement recommendations
     */
    private List<String> recommendations;

    /**
     * Last calculation timestamp
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastCalculated;

    /**
     * Data freshness indicator (minutes since last update)
     */
    private Integer dataFreshnessMinutes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GovernanceBreakdown {
        
        /**
         * Policy compliance score (30% weight)
         */
        private Double policyComplianceScore;
        private Integer activePolicies;
        private Integer violationsCount;
        private Double complianceRate;

        /**
         * Data classification score (25% weight)
         */
        private Double dataClassificationScore;
        private Integer classifiedAssets;
        private Integer totalAssets;
        private Double classificationRate;

        /**
         * Metadata completeness score (25% weight)
         */
        private Double metadataCompletenessScore;
        private Integer assetsWithMetadata;
        private Integer assetsWithBusinessContext;
        private Double metadataCompletionRate;

        /**
         * Lineage coverage score (20% weight)
         */
        private Double lineageCoverageScore;
        private Integer assetsWithLineage;
        private Integer totalLineageConnections;
        private Double lineageCoverageRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GovernanceTrendPoint {
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDateTime date;
        private Double score;
        private String period; // "daily", "weekly"
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GovernanceIssue {
        private String category; // "POLICY_VIOLATION", "MISSING_CLASSIFICATION", "INCOMPLETE_METADATA", "MISSING_LINEAGE"
        private String description;
        private String severity; // "HIGH", "MEDIUM", "LOW"
        private Integer affectedAssets;
        private String actionRequired;
        private String assignedTeam;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenchmarkComparison {
        private Double industryAverage;
        private Double peerAverage;
        private String ranking; // "EXCELLENT", "GOOD", "AVERAGE", "BELOW_AVERAGE", "POOR"
        private Integer percentile; // 0-100
        private String comparisonNote;
    }
} 