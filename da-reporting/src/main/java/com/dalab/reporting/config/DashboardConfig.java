package com.dalab.reporting.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for dashboard aggregation infrastructure
 * Includes basic caching and Feign clients for cross-service communication
 * 
 * @author DALab Development Team
 * @since 2025-01-02
 */
@Configuration
@EnableCaching
@EnableFeignClients(basePackages = "com.dalab.reporting.client")
public class DashboardConfig {
    // Basic configuration for Feign clients and caching
    // Redis and circuit breaker configuration can be added later
} 