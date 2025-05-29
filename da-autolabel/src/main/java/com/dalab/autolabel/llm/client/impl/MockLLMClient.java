package com.dalab.autolabel.llm.client.impl;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.llm.client.ILLMClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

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
} 