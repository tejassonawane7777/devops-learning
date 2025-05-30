package com.dalab.common.model.entity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DALab Asset Entity
 * 
 * Central repository for metadata about discovered data assets.
 * Represents data assets from various cloud providers with their technical and business metadata.
 * 
 * @author DALab Team
 * @version 1.0
 * @since 1.0
 */
@Entity
@Table(name = "dalab_assets", schema = "dalab_common",
       indexes = {
           @Index(name = "idx_asset_uri", columnList = "assetUri", unique = true),
           @Index(name = "idx_asset_cloud_provider", columnList = "cloudProvider"),
           @Index(name = "idx_asset_service_type", columnList = "serviceType"),
           @Index(name = "idx_asset_status", columnList = "status"),
           @Index(name = "idx_asset_name", columnList = "assetName")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {

    /**
     * Unique DALab identifier for the data asset
     */
    @Id
    @Column(name = "asset_id", columnDefinition = "UUID")
    private UUID assetId;

    /**
     * Unique identifier of the asset in its source cloud system (e.g., S3 URI, BigQuery table ID)
     */
    @NotBlank(message = "Asset URI is required")
    @Size(max = 2048, message = "Asset URI cannot exceed 2048 characters")
    @Column(name = "asset_uri", length = 2048, nullable = false, unique = true)
    private String assetUri;

    /**
     * Cloud provider (e.g., 'GCP', 'AWS', 'AZURE', 'OCI')
     */
    @NotBlank(message = "Cloud provider is required")
    @Size(max = 20, message = "Cloud provider cannot exceed 20 characters")
    @Column(name = "cloud_provider", length = 20, nullable = false)
    private String cloudProvider;

    /**
     * Cloud service type (e.g., 'GCS_BUCKET', 'S3_BUCKET', 'BIGQUERY_TABLE')
     */
    @NotBlank(message = "Service type is required")
    @Size(max = 50, message = "Service type cannot exceed 50 characters")
    @Column(name = "service_type", length = 50, nullable = false)
    private String serviceType;

    /**
     * Asset type for catalog classification (e.g., 'TABLE', 'BUCKET', 'DATABASE')
     */
    @Size(max = 50, message = "Asset type cannot exceed 50 characters")
    @Column(name = "asset_type", length = 50)
    private String assetType;

    /**
     * Native asset identifier in the source system
     */
    @Size(max = 500, message = "Native asset ID cannot exceed 500 characters")
    @Column(name = "native_asset_id", length = 500)
    private String nativeAssetId;

    /**
     * Cloud region where the asset is located
     */
    @Size(max = 50, message = "Region cannot exceed 50 characters")
    @Column(name = "region", length = 50)
    private String region;

    /**
     * Cloud connection ID used to discover this asset
     */
    @Column(name = "cloud_connection_id", columnDefinition = "UUID")
    private UUID cloudConnectionId;

    /**
     * Business name or user-defined alias for the asset
     */
    @Size(max = 255, message = "Asset name cannot exceed 255 characters")
    @Column(name = "asset_name", length = 255)
    private String assetName;

    /**
     * Business description or context for the asset
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Business metadata provided by users
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "business_metadata", columnDefinition = "jsonb")
    private Map<String, Object> businessMetadataJson;

    /**
     * Technical details (schema, size, creation date, last modified, region, etc.)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technical_metadata", columnDefinition = "jsonb")
    private Map<String, Object> technicalMetadata;

    /**
     * Additional details in JSON format
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details_json", columnDefinition = "jsonb")
    private Map<String, Object> detailsJson;

    /**
     * User who created this asset record
     */
    @Column(name = "created_by_user_id", columnDefinition = "UUID")
    private UUID createdByUserId;

    /**
     * Timestamp when DALab first discovered this asset
     */
    @Column(name = "dalab_discovered_ts")
    private Instant dalabDiscoveredTs;

    /**
     * Alternative name for discovered timestamp
     */
    @Column(name = "discovered_at")
    private Instant discoveredAt;

    /**
     * Timestamp when DALab last scanned/updated this asset's metadata
     */
    @Column(name = "dalab_last_scanned_ts")
    private Instant dalabLastScannedTs;

    /**
     * Alternative name for last scanned timestamp
     */
    @Column(name = "last_scanned_at")
    private Instant lastScannedAt;

    /**
     * Usage information (e.g., last access timestamp, access frequency)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dalab_usage_metrics", columnDefinition = "jsonb")
    private Map<String, Object> dalabUsageMetrics;

    /**
     * Status related to applied policies (e.g., applied policy IDs, compliance status per regulation)
     * Example: {"applied_policy_ids": ["uuid1", "uuid2"], "compliance_HIPAA": "COMPLIANT"}
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dalab_policy_status", columnDefinition = "jsonb")
    private Map<String, Object> dalabPolicyStatus;

    /**
     * Information about data lineage (e.g., upstream and downstream asset IDs)
     * Example: {"upstream_asset_ids": ["uuid_A"], "downstream_asset_ids": ["uuid_C"]}
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dalab_lineage_info", columnDefinition = "jsonb")
    private Map<String, Object> dalabLineageInfo;

    /**
     * Textual information about the asset's owner (e.g., email, team name)
     */
    @Column(name = "owner_info", columnDefinition = "TEXT")
    private String ownerInfo;

    /**
     * Current lifecycle status of the asset (e.g., 'ACTIVE', 'ARCHIVED', 'PENDING_DELETION', 'DELETED')
     */
    @Size(max = 20, message = "Status cannot exceed 20 characters")
    @Column(name = "status", length = 20)
    private String status;

    /**
     * Timestamp of asset record creation in DALab
     */
    @Column(name = "created_ts", nullable = false, updatable = false)
    private Instant createdTs;

    /**
     * Timestamp of last modification to asset record in DALab
     */
    @Column(name = "last_modified_ts", nullable = false)
    private Instant lastModifiedTs;

    /**
     * Constructor with required fields
     * 
     * @param assetUri the unique URI of the asset
     * @param cloudProvider the cloud provider
     * @param serviceType the service type
     */
    public Asset(String assetUri, String cloudProvider, String serviceType) {
        this.assetId = UUID.randomUUID();
        this.assetUri = assetUri;
        this.cloudProvider = cloudProvider;
        this.serviceType = serviceType;
        this.status = "ACTIVE";
    }

    /**
     * Constructor with required fields and asset name
     * 
     * @param assetUri the unique URI of the asset
     * @param cloudProvider the cloud provider
     * @param serviceType the service type
     * @param assetName the business name of the asset
     */
    public Asset(String assetUri, String cloudProvider, String serviceType, String assetName) {
        this(assetUri, cloudProvider, serviceType);
        this.assetName = assetName;
    }

    /**
     * JPA lifecycle callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdTs = now;
        this.lastModifiedTs = now;
        this.dalabDiscoveredTs = now;
        if (this.assetId == null) {
            this.assetId = UUID.randomUUID();
        }
        if (this.status == null) {
            this.status = "ACTIVE";
        }
    }

    /**
     * JPA lifecycle callback to update modification timestamp
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedTs = Instant.now();
    }

    /**
     * Check if the asset is active
     * 
     * @return true if asset status is ACTIVE, false otherwise
     */
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    /**
     * Check if the asset is archived
     * 
     * @return true if asset status is ARCHIVED, false otherwise
     */
    public boolean isArchived() {
        return "ARCHIVED".equals(status);
    }

    /**
     * Check if the asset is pending deletion
     * 
     * @return true if asset status is PENDING_DELETION, false otherwise
     */
    public boolean isPendingDeletion() {
        return "PENDING_DELETION".equals(status);
    }

    /**
     * Check if the asset is deleted
     * 
     * @return true if asset status is DELETED, false otherwise
     */
    public boolean isDeleted() {
        return "DELETED".equals(status);
    }

    /**
     * Check if the asset is from a specific cloud provider
     * 
     * @param provider the cloud provider to check
     * @return true if asset is from the specified provider, false otherwise
     */
    public boolean isFromCloudProvider(String provider) {
        return cloudProvider != null && cloudProvider.equalsIgnoreCase(provider);
    }

    /**
     * Check if the asset is of a specific service type
     * 
     * @param type the service type to check
     * @return true if asset is of the specified type, false otherwise
     */
    public boolean isOfServiceType(String type) {
        return serviceType != null && serviceType.equalsIgnoreCase(type);
    }

    /**
     * Update the last scanned timestamp to current time
     */
    public void updateLastScannedTimestamp() {
        this.dalabLastScannedTs = Instant.now();
    }

    /**
     * Mark the asset as archived
     */
    public void markAsArchived() {
        this.status = "ARCHIVED";
    }

    /**
     * Mark the asset as pending deletion
     */
    public void markAsPendingDeletion() {
        this.status = "PENDING_DELETION";
    }

    /**
     * Mark the asset as deleted
     */
    public void markAsDeleted() {
        this.status = "DELETED";
    }

    /**
     * Restore the asset to active status
     */
    public void restore() {
        this.status = "ACTIVE";
    }
} 