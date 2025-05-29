package com.dalab.autoarchival.service.impl;

import com.dalab.autoarchival.dto.ArchivalConfigDTO;
import com.dalab.autoarchival.mapper.ArchivalConfigMapper;
import com.dalab.autoarchival.model.ArchivalConfigEntity;
import com.dalab.autoarchival.repository.ArchivalConfigRepository;
import com.dalab.autoarchival.service.IArchivalConfigService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Optional;

@Service("archivalConfigService") // Specify bean name to avoid conflict if InMemory still exists
@RequiredArgsConstructor
@Slf4j
public class ArchivalConfigServiceImpl implements IArchivalConfigService {

    private final ArchivalConfigRepository configRepository;
    private final ArchivalConfigMapper configMapper;
    private static final Long GLOBAL_CONFIG_ID = 1L;

    @PostConstruct
    public void init() {
        // Ensure a default config exists if the DB is empty
        if (!configRepository.existsById(GLOBAL_CONFIG_ID)) {
            log.info("No global archival configuration found. Initializing with default values.");
            ArchivalConfigEntity defaultConfig = new ArchivalConfigEntity(
                    GLOBAL_CONFIG_ID,
                    false, // enabled
                    "STANDARD_ARCHIVE", // defaultArchivalTier
                    3650L, // defaultRetentionDays (10 years)
                    true, // requireApprovalForArchival
                    true,  // requireApprovalForRestore
                    new HashMap<>() // providerConfigs
            );
            configRepository.save(defaultConfig);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivalConfigDTO getArchivalConfig() {
        log.debug("Fetching global archival configuration.");
        Optional<ArchivalConfigEntity> entityOptional = configRepository.findById(GLOBAL_CONFIG_ID);
        // Should always exist due to PostConstruct, but handle defensively
        return entityOptional.map(configMapper::toDto)
                .orElseGet(() -> {
                    log.warn("Global archival configuration (ID: {}) not found, returning empty DTO. This should not happen after initialization.", GLOBAL_CONFIG_ID);
                    return new ArchivalConfigDTO(); // Or throw exception
                });
    }

    @Override
    @Transactional
    public void updateArchivalConfig(ArchivalConfigDTO archivalConfigDTO) {
        if (archivalConfigDTO == null) {
            throw new IllegalArgumentException("Archival configuration DTO cannot be null.");
        }
        log.info("Updating global archival configuration.");
        ArchivalConfigEntity entity = configRepository.findById(GLOBAL_CONFIG_ID)
                .orElseThrow(() -> {
                    log.error("Global archival config (ID: {}) not found for update. This is unexpected.", GLOBAL_CONFIG_ID);
                    return new IllegalStateException("Global archival configuration not found for update.");
                });
        
        configMapper.updateEntityFromDto(archivalConfigDTO, entity);
        // Ensure ID is not changed by mapper if DTO carries it over
        entity.setId(GLOBAL_CONFIG_ID); 
        configRepository.save(entity);
        log.info("Global archival configuration updated successfully.");
    }
} 