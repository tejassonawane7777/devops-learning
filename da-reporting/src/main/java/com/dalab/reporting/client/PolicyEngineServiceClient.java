package com.dalab.reporting.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Feign client for da-policyengine service
 * Enables cross-service communication for policy compliance data
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
@FeignClient(name = "da-policyengine", url = "${dalab.services.da-policyengine.url:http://localhost:8082}")
public interface PolicyEngineServiceClient {

    /**
     * Get active policies count for governance metrics
     */
    @GetMapping("/api/v1/policyengine/policies/count/active")
    Long getActivePoliciesCount();

    /**
     * Get policy violations count for compliance scoring
     */
    @GetMapping("/api/v1/policyengine/policies/violations/count")
    Long getPolicyViolationsCount(@RequestParam(required = false) String severity);

    /**
     * Get policy compliance rate
     */
    @GetMapping("/api/v1/policyengine/policies/compliance-rate")
    Double getPolicyComplianceRate();

    /**
     * Get policy compliance breakdown by category
     */
    @GetMapping("/api/v1/policyengine/policies/compliance-breakdown")
    Map<String, Object> getPolicyComplianceBreakdown();

    /**
     * Get policy action items for aggregation
     */
    @GetMapping("/api/v1/policyengine/policies/action-items")
    List<Map<String, Object>> getPolicyActionItems(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "50") Integer limit);

    /**
     * Get historical policy compliance data
     */
    @GetMapping("/api/v1/policyengine/policies/compliance-history")
    List<Map<String, Object>> getPolicyComplianceHistory(
            @RequestParam(defaultValue = "30") Integer days);
} 