package com.dalab.autoarchival.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "dalab_archival_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalConfigEntity {

    @Id
    private Long id; // Use a fixed ID, e.g., 1L, as it's a global config

    private boolean enabled;
    private String defaultArchivalTier;
    private Long defaultRetentionDays;
    private boolean requireApprovalForArchival;
    private boolean requireApprovalForRestore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, ProviderConfigData> providerConfigs; // Store as JSON

    // Static inner class for provider config data to be serialized to JSON
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProviderConfigData {
        private String archivalStorageLocation;
        private String defaultRegion;
        private Map<String, String> customProperties;
    }
} 