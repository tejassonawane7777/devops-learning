package com.dalab.catalog.model;

import java.lang.classfile.Label;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "dalab_asset_labels", schema = "dalab_catalog",
       indexes = {
           @Index(name = "idx_assetlabel_asset_id", columnList = "asset_id"),
           @Index(name = "idx_assetlabel_label_id", columnList = "label_id")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_asset_label", columnNames = {"asset_id", "label_id"})
       })
public class AssetLabelAssignment {

    @Id
    private UUID assignmentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "label_id", nullable = false)
    private Label label;

    private UUID assignedByUserId; // User who made/confirmed the assignment

    @Column(nullable = false, updatable = false)
    private Instant assignedAt;

    private Float confidenceScore; // e.g., for ML-suggested labels

    @Column(nullable = false)
    private String source; // e.g., "USER", "SYSTEM_AUTOLABEL", "DISCOVERY_RULE", "POLICY_INFERRED"

    public AssetLabelAssignment() {
        this.assignmentId = UUID.randomUUID();
    }

    @PrePersist
    protected void onPersist() {
        if (assignedAt == null) {
            assignedAt = Instant.now();
        }
    }

    // Getters and Setters
    public UUID getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(UUID assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public Label getLabel() {
        return label;
    }

    public void setLabel(Label label) {
        this.label = label;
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

    public Float getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Float confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
} 