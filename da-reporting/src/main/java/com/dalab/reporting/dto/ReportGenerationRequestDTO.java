package com.dalab.reporting.dto;

import java.util.Map;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReportGenerationRequestDTO {
    // This DTO is primarily for triggering. For output, see GeneratedReportOutputDTO.

    // Can be used to specify parameters overriding the ReportDefinition's defaults
    private Map<String, Object> parameters;

    // Optional: if a specific user ID should be associated with this request
    // Otherwise, it might be inferred from the authenticated context or be system-initiated.
    private UUID requestedByUserId;

} 