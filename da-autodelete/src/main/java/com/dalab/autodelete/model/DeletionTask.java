package com.dalab.autodelete.model;

import java.time.OffsetDateTime;
import java.util.Map;

public class DeletionTask {

    private String taskId;
    private String assetId; // ID of the asset in the catalog that this deletion task refers to
    private String gcpProjectId; // GCP Project ID where the resource resides
    private GcpResourceType resourceType; // GCS_OBJECT, GCS_FOLDER, BIGQUERY_TABLE

    // For GCS
    private String gcsBucketName;
    private String gcsObjectPath; // Full path for object, or prefix for folder

    // For BigQuery
    private String bqDatasetId;
    private String bqTableId;

    private DeletionStatus status;
    private OffsetDateTime lastAttemptedAt;
    private OffsetDateTime completedAt;
    private String failureReason;

    // Configuration specific to this deletion operation, if any (e.g., force delete)
    private Map<String, String> operationConfig;


    public enum GcpResourceType {
        GCS_BUCKET, 
        GCS_OBJECT,
        GCS_FOLDER, 
        BIGQUERY_DATASET, 
        BIGQUERY_TABLE
    }

    public enum DeletionStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        FAILED,
        REQUIRES_APPROVAL 
    }

    // Constructors, Getters, Setters
    public DeletionTask(String taskId, String assetId) {
        this.taskId = taskId;
        this.assetId = assetId;
    }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getAssetId() { return assetId; }
    public void setAssetId(String assetId) { this.assetId = assetId; }
    public String getGcpProjectId() { return gcpProjectId; }
    public void setGcpProjectId(String gcpProjectId) { this.gcpProjectId = gcpProjectId; }
    public GcpResourceType getResourceType() { return resourceType; }
    public void setResourceType(GcpResourceType resourceType) { this.resourceType = resourceType; }
    public String getGcsBucketName() { return gcsBucketName; }
    public void setGcsBucketName(String gcsBucketName) { this.gcsBucketName = gcsBucketName; }
    public String getGcsObjectPath() { return gcsObjectPath; }
    public void setGcsObjectPath(String gcsObjectPath) { this.gcsObjectPath = gcsObjectPath; }
    public String getBqDatasetId() { return bqDatasetId; }
    public void setBqDatasetId(String bqDatasetId) { this.bqDatasetId = bqDatasetId; }
    public String getBqTableId() { return bqTableId; }
    public void setBqTableId(String bqTableId) { this.bqTableId = bqTableId; }
    public DeletionStatus getStatus() { return status; }
    public void setStatus(DeletionStatus status) { this.status = status; }
    public Map<String, String> getOperationConfig() { return operationConfig; }
    public void setOperationConfig(Map<String, String> operationConfig) { this.operationConfig = operationConfig; }
    public OffsetDateTime getLastAttemptedAt() { return lastAttemptedAt; }
    public void setLastAttemptedAt(OffsetDateTime lastAttemptedAt) { this.lastAttemptedAt = lastAttemptedAt; }
    public OffsetDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
} 