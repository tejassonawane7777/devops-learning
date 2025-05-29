package com.dalab.autolabel.service;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;

/**
 * Service interface for managing ML configurations for auto-labeling.
 */
public interface IMLConfigService {

    /**
     * Updates the ML configuration.
     *
     * @param mlConfigRequest The ML configuration request DTO.
     */
    void updateMlConfig(MLConfigRequest mlConfigRequest);

    /**
     * Retrieves the current ML configuration.
     *
     * @return The current MLConfigRequest, or null if not configured.
     */
    MLConfigRequest getMlConfig();

} 