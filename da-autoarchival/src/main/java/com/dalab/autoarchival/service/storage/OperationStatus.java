package com.dalab.autoarchival.service.storage;

/**
 * Status of cloud storage operations (archival/restoration).
 */
public enum OperationStatus {
    INITIATED,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED,
    PENDING_APPROVAL
} 