package com.dalab.autodelete.model;

public enum DeletionStatus {
    PENDING_APPROVAL, // Task is awaiting approval before execution
    APPROVED,         // Task has been approved and is ready for processing
    REJECTED,         // Task has been rejected and will not be processed
    SUBMITTED,        // Task submitted directly (no approval needed) or post-approval, ready for queue
    QUEUED,           // Task is in the processing queue
    IN_PROGRESS,      // Task execution is actively in progress
    COMPLETED,        // Task completed successfully (all assets processed)
    PARTIALLY_COMPLETED, // Task completed, but some assets failed to delete
    FAILED,           // Task failed entirely or due to a critical error
    CANCELLED         // Task was cancelled before completion
} 