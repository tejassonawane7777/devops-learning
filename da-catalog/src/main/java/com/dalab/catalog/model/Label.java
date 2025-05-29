package com.dalab.catalog.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "dalab_labels", schema = "dalab_catalog",
       indexes = {
           @Index(name = "idx_label_name", columnList = "labelName", unique = true),
           @Index(name = "idx_label_category", columnList = "labelCategory")
       })
public class Label {

    @Id
    private UUID labelId;

    @Column(nullable = false, unique = true)
    private String labelName;

    @Column
    private String labelCategory; // e.g., "Sensitivity", "Classification", "Custom", "DataDomain"

    @Column(columnDefinition = "TEXT")
    private String description;

    // private UUID createdByUserId; // Link to User if needed
    // As per schema, user who created the label definition

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;
    
    // Consider adding createdByUserId as in schema
    private UUID createdByUserId;

    public Label() {
        this.labelId = UUID.randomUUID();
    }

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(UUID createdByUserId) {
        this.createdByUserId = createdByUserId;
    }
} 