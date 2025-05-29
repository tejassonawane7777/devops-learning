package com.dalab.policyengine.event;

import java.util.Map;

// This DTO represents an asset change event consumed from Kafka.
// In a real system, this would likely be a Protobuf message.
public class AssetChangeEvent {
    private String eventType; // e.g., "ASSET_CREATED", "ASSET_UPDATED"
    private String assetId; // The ID of the asset that changed
    private Map<String, Object> assetData; // Snapshot of the asset data
    // Could also include previous state for more complex diffing if needed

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

    @Override
    public String toString() {
        return "AssetChangeEvent{" +
                "eventType='" + eventType + '\'' +
                ", assetId='" + assetId + '\'' +
                // Avoid logging full assetData in real scenarios unless needed and secured
                (assetData != null ? ", assetDataKeys=" + assetData.keySet() : "") +
                '}';
    }
} 