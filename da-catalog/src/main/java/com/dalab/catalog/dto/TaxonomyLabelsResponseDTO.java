package com.dalab.catalog.dto;

import java.util.List;

public class TaxonomyLabelsResponseDTO {
    private List<TaxonomyLabelDTO> labels;

    public TaxonomyLabelsResponseDTO() {}

    public TaxonomyLabelsResponseDTO(List<TaxonomyLabelDTO> labels) {
        this.labels = labels;
    }

    public List<TaxonomyLabelDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<TaxonomyLabelDTO> labels) {
        this.labels = labels;
    }
} 