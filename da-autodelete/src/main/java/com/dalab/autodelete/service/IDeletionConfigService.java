package com.dalab.autodelete.service;

import com.dalab.autodelete.dto.DeletionConfigDTO;

public interface IDeletionConfigService {

    /**
     * Retrieves the current deletion configuration.
     * @return The current DeletionConfigDTO.
     */
    DeletionConfigDTO getDeletionConfig();

    /**
     * Updates the deletion configuration.
     * @param deletionConfigDTO The new configuration to apply.
     */
    void updateDeletionConfig(DeletionConfigDTO deletionConfigDTO);
} 