package com.dalab.catalog.dto;

import java.util.List;

public class LineageResponseDTO {
    private List<LineageAssetDTO> upstreamAssets;
    private List<LineageAssetDTO> downstreamAssets;

    public LineageResponseDTO() {}

    public LineageResponseDTO(List<LineageAssetDTO> upstreamAssets, List<LineageAssetDTO> downstreamAssets) {
        this.upstreamAssets = upstreamAssets;
        this.downstreamAssets = downstreamAssets;
    }

    // Getters and Setters
    public List<LineageAssetDTO> getUpstreamAssets() {
        return upstreamAssets;
    }

    public void setUpstreamAssets(List<LineageAssetDTO> upstreamAssets) {
        this.upstreamAssets = upstreamAssets;
    }

    public List<LineageAssetDTO> getDownstreamAssets() {
        return downstreamAssets;
    }

    public void setDownstreamAssets(List<LineageAssetDTO> downstreamAssets) {
        this.downstreamAssets = downstreamAssets;
    }
} 