package com.dalab.common.event;

import java.util.Map;

/**
 * Common event representing an asset change that can be consumed from Kafka.
 * This DTO represents asset change events that are published when assets are
 * created, updated, or deleted in the system.
 * 
 * This is a shared event class used across all DALab microservices.
 */
public class AssetChangeEvent {
    
    /**
     * The type of change that occurred to the asset
     */
    private String eventType; // e.g., "ASSET_CREATED", "ASSET_UPDATED", "ASSET_DELETED"
    
    /**
     * The unique identifier of the asset that changed
     */
    private String assetId;
    
    /**
     * Snapshot of the asset data after the change
     */
    private Map<String, Object> assetData;
    
    /**
     * Previous state of the asset (for update events)
     */
    private Map<String, Object> previousAssetData;
    
    /**
     * Timestamp when the event occurred (ISO 8601 format)
     */
    private String timestamp;
    
    /**
     * ID of the user who triggered the change
     */
    private String userId;
    
    /**
     * Source service that generated the event
     */
    private String sourceService;

    // Default constructor
    public AssetChangeEvent() {
    }

    // Constructor with essential fields
    public AssetChangeEvent(String eventType, String assetId, Map<String, Object> assetData) {
        this.eventType = eventType;
        this.assetId = assetId;
        this.assetData = assetData;
    }

    // Getters and Setters
    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public Map<String, Object> getAssetData() {
        return assetData;
    }

    public void setAssetData(Map<String, Object> assetData) {
        this.assetData = assetData;
    }

    public Map<String, Object> getPreviousAssetData() {
        return previousAssetData;
    }

    public void setPreviousAssetData(Map<String, Object> previousAssetData) {
        this.previousAssetData = previousAssetData;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    @Override
    public String toString() {
        return "AssetChangeEvent{" +
                "eventType='" + eventType + '\'' +
                ", assetId='" + assetId + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", userId='" + userId + '\'' +
                ", sourceService='" + sourceService + '\'' +
                // Avoid logging full assetData in real scenarios unless needed and secured
                (assetData != null ? ", assetDataKeys=" + assetData.keySet() : "") +
                '}';
    }
} 