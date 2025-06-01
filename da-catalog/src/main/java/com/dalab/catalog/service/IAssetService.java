package com.dalab.catalog.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.catalog.dto.AssetComplianceStatusDTO;
import com.dalab.catalog.dto.AssetInputDTO;
import com.dalab.catalog.dto.AssetLabelsPostRequestDTO;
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

public interface IAssetService {

    Page<AssetOutputDTO> getAllAssets(
        Pageable pageable,
        String cloudProvider,
        String assetType,
        String region,
        List<String> labels, // Filter by assets having ALL these labels
        String nameContains,
        UUID connectionId
        // Add other filter parameters as needed
    );

    AssetOutputDTO getAssetById(UUID assetId);
    
    AssetOutputDTO createAsset(AssetInputDTO assetInputDTO, UUID creatorUserId);
    
    AssetOutputDTO updateBusinessMetadata(UUID assetId, Map<String, Object> businessMetadata, UUID updaterUserId);
    
    /**
     * Update enhanced business context and metadata for an asset.
     * Supports steward relationships, compliance classification, and business context.
     * 
     * @param assetId the ID of the asset to update
     * @param businessMetadataInput enhanced business metadata with steward relationships and compliance info
     * @param updaterUserId the ID of the user performing the update
     * @return enhanced business metadata response with validation status and recommendations
     */
    BusinessMetadataResponseDTO updateBusinessContext(UUID assetId, BusinessMetadataInputDTO businessMetadataInput, UUID updaterUserId);
    
    /**
     * Get comprehensive business metadata for an asset.
     * Includes business context, steward relationships, compliance classification,
     * audit information, and validation status.
     * 
     * @param assetId the ID of the asset
     * @return comprehensive business metadata response with audit and validation information
     */
    BusinessMetadataResponseDTO getBusinessMetadata(UUID assetId);
    
    LineageResponseDTO getAssetLineage(UUID assetId);
    
    List<LabelOutputDTO> getAssetLabels(UUID assetId);

    List<LabelOutputDTO> assignLabelsToAsset(UUID assetId, AssetLabelsPostRequestDTO labelsToAssign, UUID assignerUserId);

    void removeLabelFromAsset(UUID assetId, String labelName, UUID removerUserId);

    /**
     * Get comprehensive usage analytics for an asset.
     * Provides insights into access patterns, user behavior, performance metrics,
     * and optimization recommendations.
     * 
     * @param assetId the ID of the asset to analyze
     * @return comprehensive usage analytics including access patterns, user analytics, performance metrics, and recommendations
     */
    AssetUsageAnalyticsDTO getAssetUsageAnalytics(UUID assetId);

    /**
     * Get comprehensive asset schema information.
     * Priority 2 endpoint: Enhanced catalog functionality with detailed schema structure.
     * 
     * @param assetId UUID of the asset
     * @return AssetSchemaDTO with detailed schema information including fields, constraints, statistics, and lineage
     */
    AssetSchemaDTO getAssetSchema(UUID assetId);

    /**
     * Get enhanced data lineage visualization information.
     * Priority 2 endpoint: Provides detailed lineage with visualization metadata for graph rendering.
     * 
     * @param assetId UUID of the asset
     * @param maxDepth Maximum depth to traverse (optional, default 5)
     * @return EnhancedLineageDTO with graph nodes, edges, and visualization metadata
     */
    EnhancedLineageDTO getEnhancedLineage(UUID assetId, Integer maxDepth);

    /**
     * Get asset-policy mapping information.
     * Priority 2 endpoint: Shows which policies apply to an asset and their compliance status.
     * 
     * @param assetId UUID of the asset
     * @return AssetPolicyMappingDTO with applicable policies and compliance information
     */
    AssetPolicyMappingDTO getAssetPolicyMapping(UUID assetId);

    /**
     * Get catalog faceted search filters.
     * Priority 2 endpoint: Provides filter metadata for advanced search and filtering in the catalog UI.
     * 
     * @return CatalogFiltersDTO with filter categories, options, and search capabilities
     */
    CatalogFiltersDTO getCatalogFilters();

    /**
     * Get asset compliance status information.
     * Priority 2 endpoint: Provides detailed compliance status and monitoring for assets.
     * 
     * @param assetId UUID of the asset
     * @return AssetComplianceStatusDTO with framework compliance, violations, and recommendations
     */
    AssetComplianceStatusDTO getAssetComplianceStatus(UUID assetId);

    // Placeholder for creating/updating assets, to be defined by POST/PUT API tasks
    // AssetOutputDTO createAsset(AssetInputDTO assetInputDTO);
    // AssetOutputDTO updateAsset(UUID assetId, AssetUpdateDTO assetUpdateDTO);
} 