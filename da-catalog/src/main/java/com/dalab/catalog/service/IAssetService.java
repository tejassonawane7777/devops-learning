package com.dalab.catalog.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.catalog.dto.AssetInputDTO;
import com.dalab.catalog.dto.AssetLabelsPostRequestDTO;
import com.dalab.catalog.dto.AssetOutputDTO;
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
    
    LineageResponseDTO getAssetLineage(UUID assetId);
    
    List<LabelOutputDTO> getAssetLabels(UUID assetId);

    List<LabelOutputDTO> assignLabelsToAsset(UUID assetId, AssetLabelsPostRequestDTO labelsToAssign, UUID assignerUserId);

    void removeLabelFromAsset(UUID assetId, String labelName, UUID removerUserId);

    // Placeholder for creating/updating assets, to be defined by POST/PUT API tasks
    // AssetOutputDTO createAsset(AssetInputDTO assetInputDTO);
    // AssetOutputDTO updateAsset(UUID assetId, AssetUpdateDTO assetUpdateDTO);
} 