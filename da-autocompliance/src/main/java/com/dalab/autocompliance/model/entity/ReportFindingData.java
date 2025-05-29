package com.dalab.autocompliance.model.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.Map;

// This is a simple POJO, not an entity. Used for JSONB mapping.
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportFindingData {
    private String checkId;
    private String description;
    private String assetId;
    private String assetType;
    private String assetName;
    private String status;
    private String severity;
    private String recommendation;
    private Map<String, Object> details;
    private String evidenceLink;
} 