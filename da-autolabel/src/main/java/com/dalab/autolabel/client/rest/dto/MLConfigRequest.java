package com.dalab.autolabel.client.rest.dto;

import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * Represents the request to configure Machine Learning (ML) settings for auto-labeling.
 * This DTO is designed to be flexible to accommodate various LLM providers and their configurations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MLConfigRequest {

    /**
     * Specifies the ML provider to be used.
     * Examples: "openai", "ollama", "gemini", "azure_openai", "vertex_ai".
     */
    private String providerType;

    /**
     * The API key for the selected ML provider, if applicable.
     * This should be stored securely.
     */
    private String apiKey;

    /**
     * The base URL for the ML provider's API.
     * Especially relevant for self-hosted models like Ollama or enterprise Azure OpenAI endpoints.
     */
    private String baseUrl;

    /**
     * The specific model name to be used from the provider.
     * Examples: "gpt-3.5-turbo", "llama2", "gemini-pro".
     */
    private String modelName;

    /**
     * The prompt template to be used for generating labels.
     * This template can include placeholders for metadata fields.
     * Example: "Based on the following metadata, suggest relevant labels: {metadata_summary}"
     */
    private String promptTemplate;
    
    /**
     * A map for any additional provider-specific parameters.
     * This allows for extending configuration without changing the DTO structure.
     * Keys could be "temperature", "maxTokens", "deploymentName" (for Azure OpenAI), etc.
     */
    private Map<String, Object> additionalParameters;

    /**
     * Configuration for how many labels to suggest.
     */
    private SuggestionConfig suggestionConfig;

    /**
     * Configuration for confidence thresholds.
     */
    private ConfidenceConfig confidenceConfig;


    /**
     * Nested DTO for label suggestion configuration.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SuggestionConfig {
        /**
         * Maximum number of labels to suggest.
         */
        private Integer maxSuggestions;

        /**
         * Whether to include confidence scores with suggestions.
         */
        private Boolean includeConfidenceScores;
    }

    /**
     * Nested DTO for confidence threshold configuration.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ConfidenceConfig {
        /**
         * Minimum confidence score for a suggestion to be considered.
         * (Value between 0.0 and 1.0)
         */
        private Double minThreshold;

        /**
         * Action to take if confidence is below the minimum threshold.
         * Examples: "REJECT", "FLAG_FOR_REVIEW"
         */
        private String actionBelowThreshold;
    }
} 