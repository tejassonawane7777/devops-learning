package com.dalab.reporting.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign client for da-catalog service
 * Enables cross-service communication for dashboard aggregation
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
@FeignClient(name = "da-catalog", url = "${dalab.services.da-catalog.url:http://localhost:8081}")
public interface CatalogServiceClient {

    /**
     * Get total asset count for governance calculations
     */
    @GetMapping("/api/v1/catalog/assets/count")
    Long getTotalAssetCount();

    /**
     * Get classified assets count for data classification metrics
     */
    @GetMapping("/api/v1/catalog/assets/count/classified")
    Long getClassifiedAssetsCount();

    /**
     * Get assets with metadata count for metadata completeness metrics
     */
    @GetMapping("/api/v1/catalog/assets/count/with-metadata")
    Long getAssetsWithMetadataCount();

    /**
     * Get assets with business context count for governance scoring
     */
    @GetMapping("/api/v1/catalog/assets/count/with-business-context")
    Long getAssetsWithBusinessContextCount();

    /**
     * Get assets with lineage count for lineage coverage metrics
     */
    @GetMapping("/api/v1/catalog/assets/count/with-lineage")
    Long getAssetsWithLineageCount();

    /**
     * Get total lineage connections count
     */
    @GetMapping("/api/v1/catalog/assets/lineage/connections/count")
    Long getTotalLineageConnectionsCount();

    /**
     * Get governance issues from catalog service
     */
    @GetMapping("/api/v1/catalog/assets/governance-issues")
    Map<String, Object> getGovernanceIssues(@RequestParam(required = false) String severity);

    /**
     * Get asset classification breakdown for scoring
     */
    @GetMapping("/api/v1/catalog/assets/classification-breakdown")
    Map<String, Long> getClassificationBreakdown();
} 