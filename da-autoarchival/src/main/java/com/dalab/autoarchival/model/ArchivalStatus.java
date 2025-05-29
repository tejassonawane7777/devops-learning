package com.dalab.autoarchival.model;

public enum ArchivalStatus {
    PENDING_APPROVAL,
    APPROVED, // Approved, ready for processing or being processed
    REJECTED,
    SUBMITTED, // Submitted directly, no approval needed, or post-approval
    IN_PROGRESS,
    COMPLETED,
    PARTIALLY_COMPLETED,
    FAILED,
    CANCELLED,
    RESTORATION_REQUESTED,
    RESTORATION_IN_PROGRESS,
    RESTORED, // Assets are available
    RESTORATION_FAILED
} 