package com.dalab.autolabel.llm.client.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Component;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.llm.client.ILLMClient;
import com.dalab.autolabel.llm.model.LLMResponse;
import com.dalab.autolabel.llm.model.LabelSuggestion;

import lombok.extern.slf4j.Slf4j;

@Component("mockLLMClient")
@Slf4j
public class MockLLMClient implements ILLMClient {

    private static final List<String> MOCK_LABELS = Arrays.asList(
            "PII", "Confidential", "Public", "Sensitive", "FinancialData",
            "HealthRecord", "SourceCode", "UserGeneratedContent", "Archive", "Temporary"
    );
    private final Random random = new Random();

    @Override
    public String getProviderName() {
        return "MOCK";
    }

    @Override
    public List<String> suggestLabels(String assetContent, MLConfigRequest mlConfig) throws Exception {
        log.info("MockLLMClient: Received request to suggest labels for asset content (first 50 chars): '{}' with config: {}", 
                assetContent.substring(0, Math.min(assetContent.length(), 50)), mlConfig.getModelName());
        
        // Simulate network delay
        Thread.sleep(50 + random.nextInt(200)); // Simulate 50-250ms delay

        int numberOfLabels = 1 + random.nextInt(3); // Suggest 1 to 3 labels
        List<String> suggested = new java.util.ArrayList<>();
        for (int i = 0; i < numberOfLabels; i++) {
            suggested.add(MOCK_LABELS.get(random.nextInt(MOCK_LABELS.size())));
        }

        log.info("MockLLMClient: Suggested labels: {}", suggested);
        return suggested;
    }

    @Override
    public boolean validateConfiguration(MLConfigRequest mlConfig) {
        log.info("MockLLMClient: Validating configuration for model: {}", mlConfig.getModelName());
        // Mock validation - always return true for testing
        return true;
    }

    @Override
    public boolean testConnection(MLConfigRequest mlConfig) {
        log.info("MockLLMClient: Testing connection for model: {}", mlConfig.getModelName());
        // Mock connection test - always return true for testing
        return true;
    }

    @Override
    public Map<String, Object> getCapabilities() {
        Map<String, Object> capabilities = new HashMap<>();
        capabilities.put("maxTokens", 4096);
        capabilities.put("supportsBatch", true);
        capabilities.put("supportsConfidence", true);
        capabilities.put("supportsReasoning", true);
        capabilities.put("provider", "MOCK");
        capabilities.put("cost", 0.0);
        return capabilities;
    }

    @Override
    public List<LabelSuggestion> suggestLabelsWithConfidence(String assetContent, MLConfigRequest mlConfig) throws Exception {
        log.info("MockLLMClient: Received request to suggest labels with confidence for asset content (first 50 chars): '{}' with config: {}", 
                assetContent.substring(0, Math.min(assetContent.length(), 50)), mlConfig.getModelName());

        // Simulate processing delay
        Thread.sleep(100 + random.nextInt(200));

        // Generate mock suggestions with confidence scores
        List<LabelSuggestion> suggestions = new ArrayList<>();
        int numSuggestions = 2 + random.nextInt(4); // 2-5 suggestions
        
        for (int i = 0; i < numSuggestions; i++) {
            String label = MOCK_LABELS.get(random.nextInt(MOCK_LABELS.size()));
            double confidence = 0.5 + (random.nextDouble() * 0.5); // 0.5-1.0 confidence
            
            suggestions.add(LabelSuggestion.builder()
                    .label(label)
                    .confidence(confidence)
                    .reasoning("Mock reasoning for " + label + " based on content analysis")
                    .category("MOCK_CATEGORY")
                    .build());
        }
        
        return suggestions;
    }

    @Override
    public List<LLMResponse> batchSuggestLabels(List<String> assetContents, MLConfigRequest mlConfig) throws Exception {
        log.info("MockLLMClient: Processing batch of {} assets with config: {}", assetContents.size(), mlConfig.getModelName());
        
        List<LLMResponse> responses = new ArrayList<>();
        
        for (String content : assetContents) {
            try {
                List<LabelSuggestion> suggestions = suggestLabelsWithConfidence(content, mlConfig);
                
                LLMResponse response = LLMResponse.builder()
                        .successful(true)
                        .suggestions(suggestions)
                        .processingTimeMs(100L + random.nextInt(200))
                        .timestamp(LocalDateTime.now())
                        .build();
                        
                responses.add(response);
            } catch (Exception e) {
                LLMResponse errorResponse = LLMResponse.builder()
                        .successful(false)
                        .errorMessage("Mock error: " + e.getMessage())
                        .processingTimeMs(50L)
                        .timestamp(LocalDateTime.now())
                        .build();
                        
                responses.add(errorResponse);
            }
        }
        
        return responses;
    }
} 