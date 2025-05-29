package com.dalab.catalog.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AssetInputDTO {

    @NotBlank(message = "Asset name is required")
    @Size(max = 255)
    private String assetName;

    @NotNull(message = "Cloud Connection ID is required")
    private UUID cloudConnectionId;

    @NotBlank(message = "Cloud provider is required")
    private String cloudProvider; // e.g., GCP, AWS, AZURE, OCI

    @NotBlank(message = "Asset type is required")
    private String assetType; // e.g., "BigQuery Dataset", "S3 Bucket"

    @NotBlank(message = "Native asset ID is required")
    @Size(max = 1024)
    private String nativeAssetId;

    @Size(max = 255)
    private String region;

    private Map<String, Object> detailsJson; // Provider-specific metadata

    // Optional: initial set of labels to apply
    private List<String> labels; 

    // createdByUserId will be set by the system/admin context, not directly from DTO
    // discoveredAt, lastScannedAt will be set by the system

    // Getters and Setters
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

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }
} 