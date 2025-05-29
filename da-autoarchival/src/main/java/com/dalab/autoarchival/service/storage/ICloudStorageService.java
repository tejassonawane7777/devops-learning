package com.dalab.autoarchival.service.storage;

import java.util.Map;
import java.util.UUID;

import com.dalab.autoarchival.model.ArchivalResult;

/**
 * Interface for cloud storage operations supporting archival and restoration.
 * Abstracts different cloud providers (AWS S3/Glacier, Azure Blob, GCP Cloud Storage).
 */
public interface ICloudStorageService {

    /**
     * Archive data to cold storage tier.
     * 
     * @param assetId The unique identifier of the asset being archived
     * @param sourceLocation The original location of the data (e.g., S3 key, blob name)
     * @param targetTier The target storage tier (e.g., "GLACIER", "ARCHIVE", "COLDLINE")
     * @param metadata Additional metadata to store with the archived object
     * @return ArchivalResult containing the archived location and operation details
     */
    ArchivalResult archiveData(UUID assetId, String sourceLocation, String targetTier, Map<String, String> metadata);

    /**
     * Restore data from cold storage to accessible tier.
     * 
     * @param assetId The unique identifier of the asset being restored
     * @param archivedLocation The location of the archived data
     * @param targetTier The target tier for restoration (e.g., "STANDARD", "HOT")
     * @return RestorationResult containing the restoration job details
     */
    RestorationResult restoreData(UUID assetId, String archivedLocation, String targetTier);

    /**
     * Get the status of an archival operation.
     * 
     * @param operationId The ID of the archival operation
     * @return OperationStatus indicating the current state
     */
    OperationStatus getArchivalStatus(String operationId);

    /**
     * Get the status of a restoration operation.
     * 
     * @param operationId The ID of the restoration operation
     * @return OperationStatus indicating the current state
     */
    OperationStatus getRestorationStatus(String operationId);

    /**
     * Calculate the cost savings from archiving data.
     * 
     * @param sourceLocation The original location
     * @param targetTier The archival tier
     * @param dataSizeBytes The size of data in bytes
     * @return CostSavingsEstimate with monthly savings information
     */
    CostSavingsEstimate calculateCostSavings(String sourceLocation, String targetTier, long dataSizeBytes);

    /**
     * Check if the storage service supports the specified cloud provider.
     * 
     * @param cloudProvider The cloud provider (AWS, AZURE, GCP)
     * @return true if supported, false otherwise
     */
    boolean supportsCloudProvider(String cloudProvider);

    /**
     * Get available storage tiers for the cloud provider.
     * 
     * @param cloudProvider The cloud provider
     * @return Array of available tier names
     */
    String[] getAvailableStorageTiers(String cloudProvider);
} 