package com.dalab.autodelete.service.storage;

/**
 * Status of deletion operations.
 */
public enum DeletionStatus {
    INITIATED,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED,
    PENDING_APPROVAL,
    VERIFIED
} 