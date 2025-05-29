package com.dalab.autolabel.service.impl;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.llm.client.ILLMClient;
import com.dalab.autolabel.service.ILLMIntegrationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class LLMIntegrationServiceImpl implements ILLMIntegrationService {

    private final Map<String, ILLMClient> llmClients; // Injected map of all ILLMClient beans

    @Autowired
    public LLMIntegrationServiceImpl(Map<String, ILLMClient> llmClients) {
        this.llmClients = llmClients;
        log.info("Initialized LLMIntegrationService with available clients: {}", llmClients.keySet());
    }

    @Override
    public List<String> suggestLabelsForAsset(String assetContent, MLConfigRequest mlConfig) throws Exception {
        if (mlConfig == null || mlConfig.getProviderType() == null) {
            log.error("MLConfig or ProviderType is null. Cannot determine LLM client.");
            // Fallback to a default mock client if no provider type is specified or use global default
            ILLMClient defaultClient = llmClients.get("mockLLMClient"); // Bean name of MockLLMClient
            if (defaultClient != null) {
                log.warn("Using default MOCK LLM client as provider type was not specified in MLConfig.");
                return defaultClient.suggestLabels(assetContent, mlConfig != null ? mlConfig : new MLConfigRequest()); // Pass a default config if null
            } else {
                throw new IllegalStateException("MLConfig.providerType is null and no default MOCK LLM client is available.");
            }
        }

        // Construct bean name based on provider type, e.g., "openaiLLMClient", "geminiLLMClient"
        // This assumes ILLMClient beans are named like "[providerType]LLMClient"
        String clientBeanName = mlConfig.getProviderType().toLowerCase() + "LLMClient"; 
        ILLMClient client = llmClients.get(clientBeanName);

        if (client == null) {
            // Fallback: try finding client by provider name if naming convention isn't strict
            Optional<ILLMClient> foundClient = llmClients.values().stream()
                    .filter(c -> c.getProviderName().equalsIgnoreCase(mlConfig.getProviderType()))
                    .findFirst();
            if (foundClient.isPresent()){
                client = foundClient.get();
                log.warn("LLM client for provider '{}' found by provider name, not bean naming convention.", mlConfig.getProviderType());
            } else {
                 log.error("No LLM client found for provider type: {}. Available clients: {}. Attempted bean name: {}", 
                        mlConfig.getProviderType(), llmClients.keySet(), clientBeanName);
                // Fallback to mock if specific client not found but mock exists
                ILLMClient mockClient = llmClients.get("mockLLMClient");
                if (mockClient != null) {
                    log.warn("Falling back to MOCK LLM client as client for '{}' was not found.", mlConfig.getProviderType());
                    return mockClient.suggestLabels(assetContent, mlConfig);
                }
                throw new IllegalArgumentException("No LLM client configured for provider: " + mlConfig.getProviderType() + " and no mock fallback.");
            }
        }

        log.info("Using LLM client: {}", client.getClass().getSimpleName());
        return client.suggestLabels(assetContent, mlConfig);
    }
} 