package com.dalab.catalog.mapper;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dalab.catalog.dto.AssetOutputDTO;
import com.dalab.common.model.entity.Asset;
import com.dalab.common.repository.IAssetLabelAssignmentRepository;

@Component
public class AssetMapper {

    private final IAssetLabelAssignmentRepository assetLabelAssignmentRepository;

    @Autowired
    public AssetMapper(IAssetLabelAssignmentRepository assetLabelAssignmentRepository) {
        this.assetLabelAssignmentRepository = assetLabelAssignmentRepository;
    }

    public AssetOutputDTO toAssetOutputDTO(Asset asset) {
        if (asset == null) {
            return null;
        }

        AssetOutputDTO dto = new AssetOutputDTO();
        dto.setAssetId(asset.getAssetId());
        dto.setAssetName(asset.getAssetName());
        dto.setCloudConnectionId(asset.getCloudConnectionId());
        dto.setCloudProvider(asset.getCloudProvider());
        dto.setAssetType(asset.getAssetType());
        dto.setNativeAssetId(asset.getNativeAssetId());
        dto.setRegion(asset.getRegion());
        dto.setDetailsJson(asset.getDetailsJson());
        dto.setDiscoveredAt(asset.getDiscoveredAt());
        dto.setLastScannedAt(asset.getLastScannedAt());
        dto.setCreatedByUserId(asset.getCreatedByUserId());
        dto.setCreatedAt(asset.getCreatedTs());
        dto.setUpdatedAt(asset.getLastModifiedTs());
        dto.setBusinessMetadataJson(asset.getBusinessMetadataJson());

        // TODO: Implement label names retrieval
        // For now, return empty list to avoid compilation errors
        dto.setLabels(Collections.emptyList());

        return dto;
    }

    public List<AssetOutputDTO> toAssetOutputDTOList(List<Asset> assets) {
        if (assets == null) {
            return Collections.emptyList();
        }
        return assets.stream()
                .map(this::toAssetOutputDTO)
                .collect(Collectors.toList());
    }
} 