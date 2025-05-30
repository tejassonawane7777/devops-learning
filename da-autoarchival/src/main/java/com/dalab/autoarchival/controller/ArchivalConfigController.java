package com.dalab.autoarchival.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dalab.autoarchival.dto.ArchivalConfigDTO;
import com.dalab.autoarchival.service.IArchivalConfigService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for managing archival configuration.
 */
@RestController
@RequestMapping("/api/v1/archival/config")
@RequiredArgsConstructor
@Slf4j
public class ArchivalConfigController {

    private final IArchivalConfigService archivalConfigService;

    /**
     * Retrieves the current archival configuration.
     * Requires ADMIN or DATA_STEWARD role.
     *
     * @return ResponseEntity with current ArchivalConfigDTO.
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD')")
    public ResponseEntity<ArchivalConfigDTO> getArchivalConfig() {
        log.info("Request to retrieve archival configuration");
        try {
            ArchivalConfigDTO config = archivalConfigService.getArchivalConfig();
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            log.error("Error retrieving archival configuration: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Updates the archival configuration.
     * Requires ADMIN role.
     *
     * @param configDTO The new archival configuration.
     * @return ResponseEntity with updated configuration.
     */
    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ArchivalConfigDTO> updateArchivalConfig(@Valid @RequestBody ArchivalConfigDTO configDTO) {
        log.info("Request to update archival configuration: {}", configDTO);
        try {
            archivalConfigService.updateArchivalConfig(configDTO);
            ArchivalConfigDTO updatedConfig = archivalConfigService.getArchivalConfig();
            return ResponseEntity.ok(updatedConfig);
        } catch (Exception e) {
            log.error("Error updating archival configuration: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
} 