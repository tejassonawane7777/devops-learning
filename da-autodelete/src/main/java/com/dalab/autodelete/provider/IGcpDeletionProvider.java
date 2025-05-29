package com.dalab.autodelete.provider;

import java.util.Map;

import com.dalab.autodelete.exception.DeletionException;
import com.dalab.autodelete.model.DeletionResult;
import com.dalab.autodelete.model.DeletionTask;

/**
 * Interface for GCP-specific deletion operations.
 */
public interface IGcpDeletionProvider {

    String PROVIDER_TYPE = "GCP"; // Constant for provider type

    /**
     * Deletes a GCS object.
     * @param task Details of the deletion task, including bucket and object path.
     * @param providerConfig Provider-specific configurations (e.g., credentials, project if not in task).
     * @return Result of the deletion operation.
     * @throws DeletionException if an error occurs.
     */
    DeletionResult deleteGcsObject(DeletionTask task, Map<String, String> providerConfig) throws DeletionException;

    /**
     * Deletes a GCS "folder" (objects with a common prefix).
     * @param task Details of the deletion task, including bucket and folder prefix.
     * @param providerConfig Provider-specific configurations.
     * @return Result of the deletion operation, potentially including count of deleted objects.
     * @throws DeletionException if an error occurs.
     */
    DeletionResult deleteGcsFolder(DeletionTask task, Map<String, String> providerConfig) throws DeletionException;

    /**
     * Deletes a BigQuery table.
     * @param task Details of the deletion task, including dataset and table ID.
     * @param providerConfig Provider-specific configurations.
     * @return Result of the deletion operation.
     * @throws DeletionException if an error occurs.
     */
    DeletionResult deleteBigQueryTable(DeletionTask task, Map<String, String> providerConfig) throws DeletionException;

} 