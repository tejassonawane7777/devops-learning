package com.dalab.autolabel.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.service.IMLConfigService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for managing AutoLabel ML configurations.
 */
@RestController
@RequestMapping("/api/v1/labeling")
@RequiredArgsConstructor
@Slf4j
public class LabelingConfigController {

    private final IMLConfigService mlConfigService;

    /**
     * Updates the Machine Learning (ML) configuration for auto-labeling.
     * Requires ADMIN role.
     *
     * @param mlConfigRequest The ML configuration request.
     * @return ResponseEntity indicating success or failure.
     */
    @PutMapping("/config/ml")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> updateMlConfiguration(@RequestBody MLConfigRequest mlConfigRequest) {
        log.info("Received request to update ML configuration: {}", mlConfigRequest);
        try {
            mlConfigService.updateMlConfig(mlConfigRequest);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            log.error("Invalid ML configuration provided: {}", e.getMessage());
            return ResponseEntity.badRequest().build(); // Or a more specific error response
        } catch (Exception e) {
            log.error("Error updating ML configuration: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves the current Machine Learning (ML) configuration for auto-labeling.
     * Requires ADMIN role.
     *
     * @return ResponseEntity with the current MLConfigRequest or not found/error.
     */
    @GetMapping("/config/ml")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<MLConfigRequest> getMlConfiguration() {
        log.info("Received request to get ML configuration.");
        try {
            MLConfigRequest config = mlConfigService.getMlConfig();
            if (config != null) {
                return ResponseEntity.ok(config);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Error retrieving ML configuration: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
} 