package com.dalab.catalog.dto;

import java.util.List;

public class AssetLabelsResponseDTO {
    private List<LabelOutputDTO> labels;

    public AssetLabelsResponseDTO() {}

    public AssetLabelsResponseDTO(List<LabelOutputDTO> labels) {
        this.labels = labels;
    }

    public List<LabelOutputDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<LabelOutputDTO> labels) {
        this.labels = labels;
    }
} 