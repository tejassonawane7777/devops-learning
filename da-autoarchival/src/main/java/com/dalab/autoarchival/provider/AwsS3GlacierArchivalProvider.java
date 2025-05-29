package com.dalab.autoarchival.provider;

import java.io.InputStream;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.dalab.autoarchival.exception.ArchivalException;
import com.dalab.autoarchival.model.ArchivalResult;
import com.dalab.autoarchival.model.ArchivalTask;
import com.dalab.autoarchival.model.RestoreResult;

@Component // Or configure as a bean in a config class
public class AwsS3GlacierArchivalProvider implements ICloudArchivalProvider {

    private static final String PROVIDER_TYPE = "AWS";
    private static final String NOT_IMPLEMENTED_MESSAGE = "AWS S3/Glacier archival feature is not yet implemented.";

    @Override
    public String getProviderType() {
        return PROVIDER_TYPE;
    }

    @Override
    public ArchivalResult archive(ArchivalTask task, InputStream dataToArchive, Map<String, String> providerSpecificConfig) throws ArchivalException {
        // TODO: Implement AWS S3/Glacier archival logic
        // 1. Configure AWS S3 Client (consider S3AsyncClient for non-blocking)
        // 2. Determine target bucket, key, storage class (e.g., GLACIER, DEEP_ARCHIVE) from providerSpecificConfig or task
        // 3. Upload InputStream to S3 with appropriate storage class.
        // 4. Populate and return ArchivalResult.
        throw new ArchivalException(NOT_IMPLEMENTED_MESSAGE);
    }

    @Override
    public RestoreResult initiateRestore(ArchivalTask task, Map<String, String> providerSpecificConfig) throws ArchivalException {
        // TODO: Implement AWS S3/Glacier restore initiation logic
        // 1. Configure AWS S3 Client.
        // 2. Use task.getArchiveId() or task.getArchiveStorageLocation() to identify the object.
        // 3. Initiate restore request (e.g., s3Client.restoreObjectV2(...)).
        // 4. Populate and return RestoreResult.
        throw new ArchivalException(NOT_IMPLEMENTED_MESSAGE);
    }
} 