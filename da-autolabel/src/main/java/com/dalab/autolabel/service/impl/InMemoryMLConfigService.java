package com.dalab.autolabel.service.impl;

import org.springframework.stereotype.Service;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.service.IMLConfigService;

import lombok.extern.slf4j.Slf4j;

/**
 * In-memory implementation of IMLConfigService.
 * This is a basic implementation and should be replaced with a persistent store in a production environment.
 */
@Service
@Slf4j
public class InMemoryMLConfigService implements IMLConfigService {

    private MLConfigRequest currentConfig;

    /**
     * Updates the ML configuration.
     *
     * @param mlConfigRequest The ML configuration request DTO.
     * @throws IllegalArgumentException if mlConfigRequest is null
     */
    @Override
    public void updateMlConfig(MLConfigRequest mlConfigRequest) {
        if (mlConfigRequest == null) {
            throw new IllegalArgumentException("ML configuration request cannot be null");
        }
        
        log.info("Updating ML configuration: {}", mlConfigRequest);
        // In a real application, perform validation and secure storage of API keys.
        this.currentConfig = mlConfigRequest;
        log.info("ML configuration updated successfully.");
        // TODO: Persist this configuration to a database or a secure configuration management system.
        // TODO: Implement secure handling of sensitive data like API keys (e.g., using Spring Vault).
    }

    /**
     * Retrieves the current ML configuration.
     *
     * @return The current MLConfigRequest, or null if not configured.
     */
    @Override
    public MLConfigRequest getMlConfig() {
        if (this.currentConfig == null) {
            log.warn("ML configuration has not been set up yet.");
            // Optionally, return a default configuration or throw an exception.
        }
        return this.currentConfig;
    }
} 