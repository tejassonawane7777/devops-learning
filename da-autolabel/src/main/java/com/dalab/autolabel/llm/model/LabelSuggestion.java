package com.dalab.autolabel.llm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a label suggestion from an LLM with associated confidence score.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelSuggestion {
    
    /**
     * The suggested label text.
     */
    private String label;
    
    /**
     * Confidence score for this suggestion (0.0 to 1.0).
     */
    private Double confidence;
    
    /**
     * Optional reasoning or explanation for this suggestion.
     */
    private String reasoning;
    
    /**
     * Category or type of this label (e.g., "PII", "BUSINESS", "TECHNICAL").
     */
    private String category;
} 