package com.dalab.catalog.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class AssetLabelsPostRequestDTO {

    @NotEmpty
    @Valid // To enable validation on elements of the list
    private List<LabelAssignmentInputDTO> labels;

    // Getters and Setters
    public List<LabelAssignmentInputDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<LabelAssignmentInputDTO> labels) {
        this.labels = labels;
    }
} 