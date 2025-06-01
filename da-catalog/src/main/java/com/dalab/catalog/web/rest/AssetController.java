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

import com.dalab.catalog.dto.AssetComplianceStatusDTO;
import com.dalab.catalog.dto.AssetInputDTO;
import com.dalab.catalog.dto.AssetLabelsPostRequestDTO;
import com.dalab.catalog.dto.AssetLabelsResponseDTO;
import com.dalab.catalog.dto.AssetOutputDTO;
import com.dalab.catalog.dto.AssetPolicyMappingDTO;
import com.dalab.catalog.dto.AssetSchemaDTO;
import com.dalab.catalog.dto.AssetUsageAnalyticsDTO;
import com.dalab.catalog.dto.BusinessMetadataInputDTO;
import com.dalab.catalog.dto.BusinessMetadataResponseDTO;
import com.dalab.catalog.dto.CatalogFiltersDTO;
import com.dalab.catalog.dto.EnhancedLineageDTO;
import com.dalab.catalog.dto.LabelOutputDTO;
import com.dalab.catalog.dto.LineageResponseDTO;
import com.dalab.catalog.security.SecurityUtils;
import com.dalab.catalog.service.IAssetService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @PutMapping("/assets/{assetId}/business-context")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_POLICY_MANAGER')") 
    @Operation(
        summary = "Update enhanced business context and metadata",
        description = "Update comprehensive business metadata including steward relationships, compliance classification, and business context",
        tags = {"Assets", "Business Metadata"}
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Business context updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid business metadata input"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
        @ApiResponse(responseCode = "404", description = "Asset not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BusinessMetadataResponseDTO> updateBusinessContext(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId,
            @Parameter(description = "Enhanced business metadata with steward relationships and compliance classification", required = true)
            @Valid @RequestBody BusinessMetadataInputDTO businessMetadataInput) {
        log.info("REST request to update enhanced business context for Asset ID: {}", assetId);
        UUID updaterUserId = SecurityUtils.getAuthenticatedUserId();

        BusinessMetadataResponseDTO response = assetService.updateBusinessContext(assetId, businessMetadataInput, updaterUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/assets/{assetId}/business-metadata")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_POLICY_MANAGER', 'ROLE_USER')") 
    @Operation(
        summary = "Get comprehensive business metadata",
        description = "Retrieve complete business metadata including business context, steward relationships, compliance classification, audit information, and validation status",
        tags = {"Assets", "Business Metadata"}
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Business metadata retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
        @ApiResponse(responseCode = "404", description = "Asset not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BusinessMetadataResponseDTO> getBusinessMetadata(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId) {
        log.info("REST request to get business metadata for Asset ID: {}", assetId);
        
        BusinessMetadataResponseDTO response = assetService.getBusinessMetadata(assetId);
        return ResponseEntity.ok(response);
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

    @GetMapping("/assets/{assetId}/usage")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_USER')")
    @Operation(
        summary = "Get asset usage analytics",
        description = "Retrieve comprehensive usage analytics for a specific asset including access patterns, user behavior, performance metrics, and optimization recommendations",
        tags = {"Asset Management"},
        responses = {
            @ApiResponse(responseCode = "200", description = "Usage analytics retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Asset not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
        }
    )
    public ResponseEntity<AssetUsageAnalyticsDTO> getAssetUsageAnalytics(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId) {
        
        AssetUsageAnalyticsDTO analytics = assetService.getAssetUsageAnalytics(assetId);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/assets/{assetId}/schema")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_DATA_ENGINEER', 'ROLE_USER')")
    @Operation(
        summary = "Get comprehensive asset schema information",
        description = "Retrieve detailed schema structure including field metadata, data types, constraints, indexes, statistics, lineage, and evolution history. This Priority 2 endpoint provides enhanced catalog functionality for complete asset understanding.",
        tags = {"Asset Management", "Schema"},
        responses = {
            @ApiResponse(
                responseCode = "200", 
                description = "Asset schema information retrieved successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AssetSchemaDTO.class),
                    examples = @ExampleObject(
                        name = "Customer Table Schema",
                        description = "Example schema for a customer table with comprehensive metadata",
                        value = """
                        {
                          "assetId": "123e4567-e89b-12d3-a456-426614174000",
                          "assetName": "customer_master_table",
                          "schemaVersion": "2.1.0",
                          "schemaType": {
                            "type": "TABLE",
                            "format": "PARQUET",
                            "encoding": "UTF-8"
                          },
                          "fields": [
                            {
                              "fieldName": "customer_id",
                              "dataType": "BIGINT",
                              "logicalType": "IDENTIFIER",
                              "nullable": false,
                              "primaryKey": true,
                              "description": "Unique identifier for customer",
                              "classification": "PII",
                              "statistics": {
                                "distinctCount": 125000,
                                "fillRate": 100.0
                              }
                            }
                          ],
                          "statistics": {
                            "totalRows": 125000,
                            "totalColumns": 5,
                            "totalSize": 52428800,
                            "compressionRatio": 0.75
                          }
                        }
                        """
                    )
                )
            ),
            @ApiResponse(responseCode = "404", description = "Asset not found"),
            @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
        }
    )
    public ResponseEntity<AssetSchemaDTO> getAssetSchema(
            @Parameter(
                description = "Unique identifier of the asset to retrieve schema information for",
                required = true,
                example = "123e4567-e89b-12d3-a456-426614174000"
            ) 
            @PathVariable UUID assetId) {
        
        AssetSchemaDTO schema = assetService.getAssetSchema(assetId);
        return ResponseEntity.ok(schema);
    }

    @GetMapping("/assets/{assetId}/lineage/enhanced")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_DATA_ENGINEER', 'ROLE_USER')")
    @Operation(
        summary = "Get enhanced data lineage visualization",
        description = "Retrieve comprehensive lineage information with visualization metadata, graph nodes, edges, statistics, and critical path analysis. This Priority 2 endpoint provides detailed lineage for interactive graph rendering.",
        tags = {"Asset Management", "Lineage"},
        responses = {
            @ApiResponse(responseCode = "200", description = "Enhanced lineage information retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Asset not found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
        }
    )
    public ResponseEntity<EnhancedLineageDTO> getEnhancedLineage(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId,
            @Parameter(description = "Maximum lineage depth to traverse", example = "5") 
            @RequestParam(required = false, defaultValue = "5") Integer maxDepth) {
        
        EnhancedLineageDTO lineage = assetService.getEnhancedLineage(assetId, maxDepth);
        return ResponseEntity.ok(lineage);
    }

    @GetMapping("/assets/{assetId}/policies")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_POLICY_MANAGER', 'ROLE_USER')")
    @Operation(
        summary = "Get asset policy mapping",
        description = "Retrieve information about which policies apply to an asset, their compliance status, risk assessment, and recommendations. This Priority 2 endpoint provides policy-asset relationship details.",
        tags = {"Asset Management", "Policy"},
        responses = {
            @ApiResponse(responseCode = "200", description = "Asset policy mapping retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Asset not found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
        }
    )
    public ResponseEntity<AssetPolicyMappingDTO> getAssetPolicyMapping(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId) {
        
        AssetPolicyMappingDTO mapping = assetService.getAssetPolicyMapping(assetId);
        return ResponseEntity.ok(mapping);
    }

    @GetMapping("/filters")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_DATA_ENGINEER', 'ROLE_USER')")
    @Operation(
        summary = "Get catalog faceted search filters",
        description = "Retrieve filter metadata for advanced search and filtering in the catalog UI. This Priority 2 endpoint provides filter categories, options, quick filters, and search capabilities.",
        tags = {"Catalog", "Search"},
        responses = {
            @ApiResponse(responseCode = "200", description = "Catalog filters retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
        }
    )
    public ResponseEntity<CatalogFiltersDTO> getCatalogFilters() {
        
        CatalogFiltersDTO filters = assetService.getCatalogFilters();
        return ResponseEntity.ok(filters);
    }

    @GetMapping("/assets/{assetId}/compliance")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_POLICY_MANAGER', 'ROLE_COMPLIANCE_OFFICER')")
    @Operation(
        summary = "Get asset compliance status",
        description = "Retrieve detailed compliance status including framework compliance, violations, controls, risk assessment, and recommendations. This Priority 2 endpoint provides comprehensive compliance monitoring.",
        tags = {"Asset Management", "Compliance"},
        responses = {
            @ApiResponse(responseCode = "200", description = "Asset compliance status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Asset not found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
        }
    )
    public ResponseEntity<AssetComplianceStatusDTO> getAssetComplianceStatus(
            @Parameter(description = "Asset ID", required = true) @PathVariable UUID assetId) {
        
        AssetComplianceStatusDTO compliance = assetService.getAssetComplianceStatus(assetId);
        return ResponseEntity.ok(compliance);
    }

    // TODO: Implement other Asset related endpoints (Taxonomy APIs)
} 