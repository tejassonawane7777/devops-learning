package com.dalab.autodelete.model;

import java.time.OffsetDateTime;

public class DeletionResult {

    private boolean success;
    private String message; // e.g., "Object deleted successfully" or error details
    private OffsetDateTime completionTimestamp;
    private long itemsDeleted; // Useful for folder deletions

    public DeletionResult(boolean success, String message, long itemsDeleted) {
        this.success = success;
        this.message = message;
        this.itemsDeleted = itemsDeleted;
        this.completionTimestamp = OffsetDateTime.now();
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public OffsetDateTime getCompletionTimestamp() { return completionTimestamp; }
    public void setCompletionTimestamp(OffsetDateTime completionTimestamp) { this.completionTimestamp = completionTimestamp; }
    public long getItemsDeleted() { return itemsDeleted; }
    public void setItemsDeleted(long itemsDeleted) { this.itemsDeleted = itemsDeleted; }
} 