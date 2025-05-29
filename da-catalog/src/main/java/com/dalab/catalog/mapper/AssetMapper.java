package com.dalab.catalog.mapper;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dalab.catalog.repository.AssetLabelAssignmentRepository;

@Component
public class AssetMapper {

    private final AssetLabelAssignmentRepository assetLabelAssignmentRepository;

    @Autowired
    public AssetMapper(AssetLabelAssignmentRepository assetLabelAssignmentRepository) {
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
        dto.setCreatedAt(asset.getCreatedAt());
        dto.setUpdatedAt(asset.getUpdatedAt());
        dto.setBusinessMetadataJson(asset.getBusinessMetadataJson());

        List<String> labelNames = assetLabelAssignmentRepository.findLabelNamesByAssetId(asset.getAssetId());
        dto.setLabels(labelNames);
        // dto.setLabels(Collections.emptyList()); // Placeholder for now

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