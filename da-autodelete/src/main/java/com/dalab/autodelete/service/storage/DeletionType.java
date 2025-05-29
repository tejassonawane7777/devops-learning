package com.dalab.autodelete.service.storage;

/**
 * Types of deletion operations available.
 */
public enum DeletionType {
    /**
     * Soft delete - mark as deleted but keep data recoverable for a period.
     */
    SOFT,
    
    /**
     * Hard delete - permanently remove data from storage.
     */
    HARD,
    
    /**
     * Secure overwrite - overwrite data multiple times before deletion for compliance.
     */
    SECURE_OVERWRITE,
    
    /**
     * Immediate delete - delete data immediately without any recovery period.
     */
    IMMEDIATE
} 