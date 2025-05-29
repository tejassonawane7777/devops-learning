package com.dalab.autolabel.llm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Represents a complete response from an LLM including suggestions and metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LLMResponse {
    
    /**
     * The input content that was processed.
     */
    private String inputContent;
    
    /**
     * List of label suggestions with confidence scores.
     */
    private List<LabelSuggestion> suggestions;
    
    /**
     * Overall confidence in the response quality.
     */
    private Double overallConfidence;
    
    /**
     * Processing time in milliseconds.
     */
    private Long processingTimeMs;
    
    /**
     * Timestamp when the response was generated.
     */
    private LocalDateTime timestamp;
    
    /**
     * The LLM provider used.
     */
    private String provider;
    
    /**
     * The model name used.
     */
    private String modelName;
    
    /**
     * Number of tokens used in the request.
     */
    private Integer tokensUsed;
    
    /**
     * Cost of the request (if applicable).
     */
    private Double estimatedCost;
    
    /**
     * Any additional metadata from the LLM response.
     */
    private Map<String, Object> metadata;
    
    /**
     * Error message if the request failed.
     */
    private String errorMessage;
    
    /**
     * Whether the response was successful.
     */
    private Boolean successful;
} 