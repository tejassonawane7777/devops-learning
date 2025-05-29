package com.dalab.reporting.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.dalab.reporting.model.ReportStatus;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GeneratedReportOutputDTO {
    private UUID id;
    private String reportKey; // From associated ReportDefinition
    private String reportDisplayName; // From associated ReportDefinition
    private ReportStatus status;
    private Map<String, Object> generationParameters;
    private Object reportContent; // Can be String (URI, CSV) or Map/Object (JSON)
    private String failureReason;
    private Instant requestedAt;
    private Instant startedAt;
    private Instant completedAt;
    private UUID requestedByUserId;
} 