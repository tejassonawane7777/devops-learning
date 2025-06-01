package com.dalab.reporting.service;

import com.dalab.reporting.dto.ActionItemsDTO;
import com.dalab.reporting.dto.CostSavingsDTO;
import com.dalab.reporting.dto.GovernanceScoreDTO;

/**
 * Service interface for DALab Dashboard Aggregation operations
 * Provides cross-service data aggregation for role-based dashboards
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
public interface IDashboardService {

    /**
     * Calculate comprehensive governance score with weighted metrics
     * Aggregates data from da-catalog, da-autocompliance, and da-policyengine
     * 
     * @param includeHistory whether to include 30-day historical trend data
     * @param includeBenchmark whether to include industry benchmark comparison
     * @return governance score with breakdown, trends, and recommendations
     */
    GovernanceScoreDTO getGovernanceScore(Boolean includeHistory, Boolean includeBenchmark);

    /**
     * Calculate comprehensive cost savings analysis
     * Aggregates data from da-autoarchival, da-autodelete, and cloud provider APIs
     * 
     * @param includeProjections whether to include future savings projections
     * @param timeframe analysis timeframe: "30_DAYS", "90_DAYS", "12_MONTHS", "ALL_TIME"
     * @return cost savings analysis with ROI calculation and opportunities
     */
    CostSavingsDTO getCostSavings(Boolean includeProjections, String timeframe);

    /**
     * Aggregate action items from all DALab services
     * Collects data from da-autocompliance, da-policyengine, da-catalog, da-discovery
     * 
     * @param assignedToUser filter to show only items assigned to current user
     * @param severity filter by severity level
     * @param status filter by status
     * @param limit maximum number of action items to return
     * @return aggregated action items with SLA and business impact metrics
     */
    ActionItemsDTO getActionItems(Boolean assignedToUser, String severity, String status, Integer limit);

    /**
     * Refresh all dashboard caches for performance optimization
     * Triggers cache warming for common dashboard queries
     */
    void refreshAllCaches();
} 