package com.dalab.autodelete.provider;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.dalab.autodelete.exception.DeletionException;
import com.dalab.autodelete.model.DeletionResult;
import com.dalab.autodelete.model.DeletionTask;

@Component // Or configure as a bean
public class GcpDeletionProvider implements IGcpDeletionProvider {

    private static final String NOT_IMPLEMENTED_MESSAGE = "GCP deletion feature is not yet implemented for this resource type.";

    @Override
    public DeletionResult deleteGcsObject(DeletionTask task, Map<String, String> providerConfig) throws DeletionException {
        // TODO: Implement GCS object deletion
        // 1. Get GCS client (com.google.cloud.storage.Storage)
        // 2. Use task.getGcsBucketName(), task.getGcsObjectPath()
        // 3. Call storage.delete(bucketName, objectPath)
        // 4. Return DeletionResult
        throw new DeletionException(String.format("GCS object deletion for '%s/%s' not yet implemented.", task.getGcsBucketName(), task.getGcsObjectPath()));
    }

    @Override
    public DeletionResult deleteGcsFolder(DeletionTask task, Map<String, String> providerConfig) throws DeletionException {
        // TODO: Implement GCS folder deletion (iterating and deleting objects with prefix)
        // 1. Get GCS client
        // 2. List objects with prefix task.getGcsObjectPath() in bucket task.getGcsBucketName()
        // 3. Delete each object found
        // 4. Return DeletionResult with count of items deleted
        throw new DeletionException(String.format("GCS folder deletion for prefix '%s' in bucket '%s' not yet implemented.", task.getGcsObjectPath(), task.getGcsBucketName()));
    }

    @Override
    public DeletionResult deleteBigQueryTable(DeletionTask task, Map<String, String> providerConfig) throws DeletionException {
        // TODO: Implement BigQuery table deletion
        // 1. Get BigQuery client (com.google.cloud.bigquery.BigQuery)
        // 2. Use task.getGcpProjectId(), task.getBqDatasetId(), task.getBqTableId()
        // 3. Call bigquery.delete(TableId.of(projectId, datasetId, tableId))
        // 4. Return DeletionResult
        throw new DeletionException(String.format("BigQuery table deletion for '%s:%s.%s' not yet implemented.", task.getGcpProjectId(), task.getBqDatasetId(), task.getBqTableId()));
    }
} 