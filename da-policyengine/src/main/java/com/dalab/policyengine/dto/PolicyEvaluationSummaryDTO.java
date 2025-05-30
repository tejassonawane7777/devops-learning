package com.dalab.policyengine.dto;

import java.time.Instant;
import java.util.UUID;

import com.dalab.policyengine.model.PolicyEvaluationStatus;

public class PolicyEvaluationSummaryDTO {
    private UUID id;
    private UUID policyId;
    private String policyName;
    private String targetAssetId;
    private PolicyEvaluationStatus status;
    private Instant evaluatedAt;

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPolicyId() {
        return policyId;
    }

    public void setPolicyId(UUID policyId) {
        this.policyId = policyId;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public String getTargetAssetId() {
        return targetAssetId;
    }

    public void setTargetAssetId(String targetAssetId) {
        this.targetAssetId = targetAssetId;
    }

    public PolicyEvaluationStatus getStatus() {
        return status;
    }

    public void setStatus(PolicyEvaluationStatus status) {
        this.status = status;
    }

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(Instant evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
} 