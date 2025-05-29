package com.dalab.reporting.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

// Placeholder DTO - ideally this would come from da-protos or a shared library
@Data
@NoArgsConstructor
public class PolicyActionEventDTO {
    private UUID eventId;
    private Instant eventTimestamp;
    private String policyId;
    private String policyName;
    private String ruleId; // Optional, if action is rule-specific
    private String ruleName; // Optional
    private UUID targetAssetId;
    private String actionType; // e.g., "NOTIFY_ADMIN", "AUTO_TAG", "QUARANTINE_ASSET"
    private Map<String, Object> actionParameters; // Specifics for the action
    private String evaluationStatus; // e.g., "FAIL", "WARN"
    private Map<String, Object> evaluationDetails; // e.g., what conditions triggered it
} 