package com.dalab.policyengine.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.dalab.policyengine.model.PolicyEvaluationStatus;

public class PolicyEvaluationOutputDTO {
    private UUID id;
    private UUID policyId;
    private String policyName; // For convenience
    private String targetAssetId;
    private PolicyEvaluationStatus status;
    private Map<String, Object> evaluationDetails; // e.g., facts used, rules evaluated, outcome per rule
    private Map<String, Object> triggeredActions; // Actions taken based on the policy
    private Instant evaluatedAt;
    private UUID evaluationTriggeredByUserId;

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

    public Map<String, Object> getEvaluationDetails() {
        return evaluationDetails;
    }

    public void setEvaluationDetails(Map<String, Object> evaluationDetails) {
        this.evaluationDetails = evaluationDetails;
    }

    public Map<String, Object> getTriggeredActions() {
        return triggeredActions;
    }

    public void setTriggeredActions(Map<String, Object> triggeredActions) {
        this.triggeredActions = triggeredActions;
    }

    public Instant getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(Instant evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    public UUID getEvaluationTriggeredByUserId() {
        return evaluationTriggeredByUserId;
    }

    public void setEvaluationTriggeredByUserId(UUID evaluationTriggeredByUserId) {
        this.evaluationTriggeredByUserId = evaluationTriggeredByUserId;
    }
} 