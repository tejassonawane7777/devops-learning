package com.dalab.autoarchival.provider;

import com.dalab.autoarchival.exception.ArchivalException;
import com.dalab.autoarchival.model.ArchivalResult;
import com.dalab.autoarchival.model.ArchivalTask;
import com.dalab.autoarchival.model.RestoreResult;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Map;

@Component // Or configure as a bean in a config class
public class GcsArchiveStorageProvider implements ICloudArchivalProvider {

    private static final String PROVIDER_TYPE = "GCP";
    private static final String NOT_IMPLEMENTED_MESSAGE = "GCP Cloud Storage archival feature is not yet implemented.";

    @Override
    public String getProviderType() {
        return PROVIDER_TYPE;
    }

    @Override
    public ArchivalResult archive(ArchivalTask task, InputStream dataToArchive, Map<String, String> providerSpecificConfig) throws ArchivalException {
        // TODO: Implement GCS archival logic
        // 1. Configure GCS Storage client.
        // 2. Determine target bucket, object name, storage class (e.g., ARCHIVE) from providerSpecificConfig or task.
        // 3. Upload InputStream to GCS.
        // 4. Populate and return ArchivalResult.
        throw new ArchivalException(NOT_IMPLEMENTED_MESSAGE);
    }

    @Override
    public RestoreResult initiateRestore(ArchivalTask task, Map<String, String> providerSpecificConfig) throws ArchivalException {
        // TODO: Implement GCS restore logic (GCS restore is typically just changing storage class or direct download if not in coldline/archive that requires restore step)
        // For GCS "Archive" class, objects are accessible directly but with higher retrieval costs/times.
        // A "restore" might mean copying to a standard storage class bucket or simply noting accessibility.
        throw new ArchivalException(NOT_IMPLEMENTED_MESSAGE);
    }
} 