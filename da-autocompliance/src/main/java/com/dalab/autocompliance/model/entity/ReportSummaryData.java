package com.dalab.autocompliance.model.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

// This is a simple POJO, not an entity. Used for JSONB mapping.
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportSummaryData {
    private int totalChecks;
    private int compliantChecks;
    private int nonCompliantChecks;
    private int errorChecks;
    private double complianceScore;
} 