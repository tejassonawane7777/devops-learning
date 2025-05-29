package com.dalab.autodelete.service.storage;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of deletion verification for compliance purposes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionVerificationResult {
    
    private String operationId;
    private boolean isCompletelyDeleted;
    private boolean isCompliant;
    private List<String> complianceStandards; // e.g., ["GDPR", "HIPAA"]
    private LocalDateTime verificationTimestamp;
    private String verificationMethod;
    private List<String> remainingTraces; // Any remaining data traces found
    private String certificateUrl; // URL to compliance certificate if available
    private String auditTrail; // Audit trail information
} 