package com.dalab.catalog.dto;

import java.util.UUID;

// DTO for assigning a single label
public class LabelAssignmentInputDTO {
    // Allow providing either labelName or labelId to identify the label
    private String labelName;
    private UUID labelId;

    private Double confidenceScore; // Optional
    private String source;         // Optional, e.g., "USER_PROVIDED", "RULE_BASED"

    // Getters and Setters
    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public UUID getLabelId() {
        return labelId;
    }

    public void setLabelId(UUID labelId) {
        this.labelId = labelId;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
} 