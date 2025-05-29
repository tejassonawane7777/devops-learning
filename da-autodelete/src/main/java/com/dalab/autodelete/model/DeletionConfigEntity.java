package com.dalab.autodelete.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
// import org.hibernate.annotations.JdbcTypeCode; // Not needed if not using complex JSON types directly here
// import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "dalab_deletion_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeletionConfigEntity {

    @Id
    private Long id; // Use a fixed ID, e.g., 1L, as it's a global config

    private boolean enabled;
    private boolean softDeleteByDefault;
    private Long defaultSoftDeleteRetentionDays;
    private boolean requireApprovalForHardDelete;
    private boolean requireApprovalForSoftDelete;

    @ElementCollection(fetch = FetchType.EAGER) // Store as a collection of strings
    @CollectionTable(name = "dalab_deletion_config_notification_emails", joinColumns = @JoinColumn(name = "config_id"))
    @Column(name = "email")
    private List<String> notificationEmailsOnError;

    // If you add more complex configurations like per-provider or per-tag rules that are better stored as JSON,
    // you can use @JdbcTypeCode(SqlTypes.JSON) similar to da-autoarchival's ProviderConfigData.
    // For example:
    // @JdbcTypeCode(SqlTypes.JSON)
    // @Column(columnDefinition = "jsonb")
    // private Map<String, DeletionStrategyData> deletionStrategies; 
    // public static class DeletionStrategyData { /* fields */ }
} 