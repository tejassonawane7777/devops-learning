package com.dalab.reporting.model;

public enum ReportStatus {
    PENDING,        // Report generation has been requested/scheduled but not yet started
    GENERATING,     // Report generation is in progress
    COMPLETED,      // Report generation finished successfully
    FAILED,         // Report generation failed
    CANCELLED       // Report generation was cancelled
} 