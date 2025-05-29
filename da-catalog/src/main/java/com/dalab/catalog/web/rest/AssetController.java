package com.dalab.catalog.web.rest;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.dalab.catalog.dto.AssetInputDTO;
import com.dalab.catalog.dto.AssetLabelsPostRequestDTO;
import com.dalab.catalog.dto.AssetLabelsResponseDTO;
import com.dalab.catalog.dto.AssetOutputDTO;
import com.dalab.catalog.dto.LabelOutputDTO;
import com.dalab.catalog.dto.LineageResponseDTO;
import com.dalab.catalog.security.SecurityUtils;
import com.dalab.catalog.service.IAssetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/catalog") // Base path for catalog service
public class AssetController {

    private static final Logger log = LoggerFactory.getLogger(AssetController.class);

    private final IAssetService assetService;

    @Autowired
    public AssetController(IAssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping("/assets")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Adjust roles as needed
    public ResponseEntity<Page<AssetOutputDTO>> getAllAssets(
            @PageableDefault(size = 20, sort = "assetName") Pageable pageable,
            @RequestParam(required = false) String cloudProvider,
            @RequestParam(required = false) String assetType,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) List<String> labels,
            @RequestParam(required = false) String nameContains,
            @RequestParam(required = false) UUID connectionId) {
        log.info("REST request to get all Assets with filters: provider={}, type={}, region={}, labels={}, name={}, connectionId={}",
                cloudProvider, assetType, region, labels, nameContains, connectionId);
        Page<AssetOutputDTO> assetPage = assetService.getAllAssets(pageable, cloudProvider, assetType, region, labels, nameContains, connectionId);
        return ResponseEntity.ok(assetPage);
    }

    @GetMapping("/assets/{assetId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Adjust roles
    public ResponseEntity<AssetOutputDTO> getAssetById(@PathVariable UUID assetId) {
        log.info("REST request to get Asset by id: {}", assetId);
        AssetOutputDTO assetDTO = assetService.getAssetById(assetId);
        return ResponseEntity.ok(assetDTO);
    }

    @PostMapping("/assets")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @systemSecurityService.isSystemUser(authentication)") // Example: Admin or System
    public ResponseEntity<AssetOutputDTO> createAsset(@Valid @RequestBody AssetInputDTO assetInputDTO) {
        log.info("REST request to create Asset: {}", assetInputDTO.getAssetName());
        UUID creatorUserId = SecurityUtils.getAuthenticatedUserId();

        AssetOutputDTO createdAsset = assetService.createAsset(assetInputDTO, creatorUserId);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdAsset.getAssetId())
                .toUri();

        return ResponseEntity.created(location).body(createdAsset);
    }
    
    @PutMapping("/assets/{assetId}/metadata/business")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD')") // Example roles, adjust as needed
    public ResponseEntity<AssetOutputDTO> updateBusinessMetadata(
            @PathVariable UUID assetId,
            @RequestBody Map<String, Object> businessMetadata) {
        log.info("REST request to update business metadata for Asset ID: {}", assetId);
        UUID updaterUserId = SecurityUtils.getAuthenticatedUserId();

        AssetOutputDTO updatedAsset = assetService.updateBusinessMetadata(assetId, businessMetadata, updaterUserId);
        return ResponseEntity.ok(updatedAsset);
    }

    @GetMapping("/assets/{assetId}/lineage")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Adjust roles as needed
    public ResponseEntity<LineageResponseDTO> getAssetLineage(@PathVariable UUID assetId) {
        log.info("REST request to get lineage for Asset ID: {}", assetId);
        LineageResponseDTO lineageResponse = assetService.getAssetLineage(assetId);
        return ResponseEntity.ok(lineageResponse);
    }

    @GetMapping("/assets/{assetId}/labels")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Adjust roles
    public ResponseEntity<AssetLabelsResponseDTO> getAssetLabels(@PathVariable UUID assetId) {
        log.info("REST request to get labels for Asset ID: {}", assetId);
        List<LabelOutputDTO> labels = assetService.getAssetLabels(assetId);
        return ResponseEntity.ok(new AssetLabelsResponseDTO(labels));
    }

    @PostMapping("/assets/{assetId}/labels")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Or more specific roles like Data Steward
    public ResponseEntity<AssetLabelsResponseDTO> assignLabelsToAsset(
            @PathVariable UUID assetId,
            @Valid @RequestBody AssetLabelsPostRequestDTO labelsToAssignRequest) {
        log.info("REST request to assign labels to Asset ID: {}", assetId);
        UUID assignerUserId = SecurityUtils.getAuthenticatedUserId();

        List<LabelOutputDTO> updatedLabels = assetService.assignLabelsToAsset(assetId, labelsToAssignRequest, assignerUserId);
        return ResponseEntity.ok(new AssetLabelsResponseDTO(updatedLabels));
    }

    @DeleteMapping("/assets/{assetId}/labels/{labelName}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')") // Or more specific roles
    public ResponseEntity<Void> removeLabelFromAsset(
            @PathVariable UUID assetId,
            @PathVariable String labelName) {
        log.info("REST request to remove label '{}' from Asset ID: {}", labelName, assetId);
        UUID removerUserId = SecurityUtils.getAuthenticatedUserId();

        assetService.removeLabelFromAsset(assetId, labelName, removerUserId);
        return ResponseEntity.noContent().build();
    }

    // TODO: Implement other Asset related endpoints (Taxonomy APIs)
} 