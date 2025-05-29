package com.dalab.catalog.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssetOutputDTO {

    private UUID assetId;
    private String assetName;
    private UUID cloudConnectionId;
    private String cloudProvider;
    private String assetType;
    private String nativeAssetId;
    private String region;
    private Map<String, Object> detailsJson; // Or a more structured DTO if details are well-defined
    private Instant discoveredAt;
    private Instant lastScannedAt;
    private UUID createdByUserId; // Or a UserSummaryDTO
    private Instant createdAt;
    private Instant updatedAt;
    private List<String> labels; // List of applied label names
    private Map<String, Object> businessMetadataJson;
    // private List<LabelDTO> labels; // Or list of LabelDTOs for more details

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

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public Map<String, Object> getBusinessMetadataJson() {
        return businessMetadataJson;
    }

    public void setBusinessMetadataJson(Map<String, Object> businessMetadataJson) {
        this.businessMetadataJson = businessMetadataJson;
    }
} 