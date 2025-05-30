package com.dalab.catalog.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LabelOutputDTO {
    // Fields from Label entity
    private UUID labelId;
    private String labelName;
    private String labelCategory;
    private String description;
    // private UUID labelCreatedByUserId; // If needed to distinguish from assignment user
    // private Instant labelCreatedAt;
    // private Instant labelUpdatedAt;

    // Fields from AssetLabelAssignment entity
    private UUID assignedByUserId; // User who assigned this label to the asset
    private Instant assignedAt;     // When this specific assignment was made
    private Double confidenceScore;
    private String source;          // Source of this specific assignment

    public LabelOutputDTO() {}

    // Getters and Setters
    public UUID getLabelId() {
        return labelId;
    }

    public void setLabelId(UUID labelId) {
        this.labelId = labelId;
    }

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public String getLabelCategory() {
        return labelCategory;
    }

    public void setLabelCategory(String labelCategory) {
        this.labelCategory = labelCategory;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getAssignedByUserId() {
        return assignedByUserId;
    }

    public void setAssignedByUserId(UUID assignedByUserId) {
        this.assignedByUserId = assignedByUserId;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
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