package com.dalab.autoarchival.service;

import com.dalab.autoarchival.dto.ArchivalConfigDTO;

public interface IArchivalConfigService {

    /**
     * Retrieves the current archival configuration.
     * @return The current ArchivalConfigDTO, or a default/empty one if not configured.
     */
    ArchivalConfigDTO getArchivalConfig();

    /**
     * Updates the archival configuration.
     * @param archivalConfigDTO The new configuration to apply.
     */
    void updateArchivalConfig(ArchivalConfigDTO archivalConfigDTO);
} 