package com.dalab.catalog.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(name = "dalab_assets", schema = "dalab_catalog",
       indexes = {
           @Index(name = "idx_asset_cloud_connection_id", columnList = "cloudConnectionId"),
           @Index(name = "idx_asset_asset_type", columnList = "assetType"),
           @Index(name = "idx_asset_native_asset_id", columnList = "nativeAssetId", unique = true) // Assuming native ID should be unique
       })
public class Asset {

    @Id
    private UUID assetId;

    @Column(nullable = false)
    private String assetName;

    @Column(nullable = false)
    private UUID cloudConnectionId; // Links to the connection in da-admin-service

    @Column(nullable = false)
    private String cloudProvider; // e.g., GCP, AWS, AZURE, OCI

    @Column(nullable = false)
    private String assetType; // e.g., "BigQuery Dataset", "S3 Bucket", "Azure Blob Container"

    @Column(nullable = false, length = 1024) // Native ID can be long
    private String nativeAssetId;

    @Column
    private String region;

    @Lob // For potentially large JSON strings, though JSONB is usually better handled by @JdbcTypeCode
    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> detailsJson; // Provider-specific metadata

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> businessMetadataJson; // Business-specific, user-editable metadata

    private Instant discoveredAt; // Timestamp of first discovery
    private Instant lastScannedAt; // Timestamp of the last scan that updated this asset

    // @ManyToOne(fetch = FetchType.LAZY) // Assuming dalab_users table is defined elsewhere or by another service
    // @JoinColumn(name = "created_by_user_id")
    // private User createdByUser; // If User entity is part of this service
    private UUID createdByUserId; // Simpler: store user ID directly

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    public Asset() {
        this.assetId = UUID.randomUUID();
    }

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // Getters and Setters
    public UUID getAssetId() {
        return assetId;
    }

    public void setAssetId(UUID assetId) {
        this.assetId = assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public UUID getCloudConnectionId() {
        return cloudConnectionId;
    }

    public void setCloudConnectionId(UUID cloudConnectionId) {
        this.cloudConnectionId = cloudConnectionId;
    }

    public String getCloudProvider() {
        return cloudProvider;
    }

    public void setCloudProvider(String cloudProvider) {
        this.cloudProvider = cloudProvider;
    }

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

    public String getNativeAssetId() {
        return nativeAssetId;
    }

    public void setNativeAssetId(String nativeAssetId) {
        this.nativeAssetId = nativeAssetId;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Map<String, Object> getDetailsJson() {
        return detailsJson;
    }

    public void setDetailsJson(Map<String, Object> detailsJson) {
        this.detailsJson = detailsJson;
    }

    public Map<String, Object> getBusinessMetadataJson() {
        return businessMetadataJson;
    }

    public void setBusinessMetadataJson(Map<String, Object> businessMetadataJson) {
        this.businessMetadataJson = businessMetadataJson;
    }

    public Instant getDiscoveredAt() {
        return discoveredAt;
    }

    public void setDiscoveredAt(Instant discoveredAt) {
        this.discoveredAt = discoveredAt;
    }

    public Instant getLastScannedAt() {
        return lastScannedAt;
    }

    public void setLastScannedAt(Instant lastScannedAt) {
        this.lastScannedAt = lastScannedAt;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(UUID createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
} 