package com.dalab.catalog.dto;

import java.util.UUID;

public class LineageAssetDTO {
    private UUID assetId;
    private String assetName;
    private String assetType;
    private String cloudProvider;
    // Add relationshipType if showing direct relationship context in this DTO
    // private String relationshipType;

    public LineageAssetDTO() {}

    public LineageAssetDTO(UUID assetId, String assetName, String assetType, String cloudProvider) {
        this.assetId = assetId;
        this.assetName = assetName;
        this.assetType = assetType;
        this.cloudProvider = cloudProvider;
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

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

    public String getCloudProvider() {
        return cloudProvider;
    }

    public void setCloudProvider(String cloudProvider) {
        this.cloudProvider = cloudProvider;
    }
} 