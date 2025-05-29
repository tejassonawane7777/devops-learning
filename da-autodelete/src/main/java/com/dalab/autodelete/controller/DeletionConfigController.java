package com.dalab.autodelete.controller;

import com.dalab.autodelete.dto.DeletionConfigDTO;
import com.dalab.autodelete.service.IDeletionConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/deletion/config")
@Tag(name = "Deletion Configuration API", description = "APIs for managing auto-deletion configurations")
@RequiredArgsConstructor
public class DeletionConfigController {

    private final IDeletionConfigService deletionConfigService;

    @Operation(summary = "Get current deletion configuration",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Successfully retrieved configuration"),
                   @ApiResponse(responseCode = "403", description = "Forbidden if user does not have required role")
               })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD')")
    public ResponseEntity<DeletionConfigDTO> getDeletionConfiguration() {
        return ResponseEntity.ok(deletionConfigService.getDeletionConfig());
    }

    @Operation(summary = "Update deletion configuration",
               description = "Updates the global auto-deletion configuration. Only ADMINs can perform this.",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Configuration updated successfully"),
                   @ApiResponse(responseCode = "400", description = "Invalid configuration provided"),
                   @ApiResponse(responseCode = "403", description = "Forbidden if user is not an ADMIN")
               })
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateDeletionConfiguration(@RequestBody DeletionConfigDTO deletionConfigDTO) {
        try {
            deletionConfigService.updateDeletionConfig(deletionConfigDTO);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 