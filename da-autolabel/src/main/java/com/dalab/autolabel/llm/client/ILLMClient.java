package com.dalab.autolabel.llm.client;

import java.util.List;
import java.util.Map;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import com.dalab.autolabel.llm.model.LLMResponse;
import com.dalab.autolabel.llm.model.LabelSuggestion;

/**
 * Interface for a client that interacts with a Large Language Model (LLM).
 * Provides abstraction for different LLM providers (OpenAI, Gemini, Ollama, etc.).
 */
public interface ILLMClient {

    /**
     * Gets the provider name for this LLM client (e.g., "OPENAI", "GEMINI", "OLLAMA").
     *
     * @return The provider name.
     */
    String getProviderName();

    /**
     * Suggests a list of labels for the given asset content/metadata using the LLM.
     *
     * @param assetContent A string representation of the asset content or relevant metadata.
     * @param mlConfig The ML configuration to use, containing model details, prompt templates, etc.
     * @return A list of suggested label strings.
     * @throws Exception if there is an error during LLM interaction.
     */
    List<String> suggestLabels(String assetContent, MLConfigRequest mlConfig) throws Exception;

    /**
     * Suggests labels with confidence scores for better decision making.
     *
     * @param assetContent A string representation of the asset content or relevant metadata.
     * @param mlConfig The ML configuration to use, containing model details, prompt templates, etc.
     * @return A list of label suggestions with confidence scores.
     * @throws Exception if there is an error during LLM interaction.
     */
    List<LabelSuggestion> suggestLabelsWithConfidence(String assetContent, MLConfigRequest mlConfig) throws Exception;

    /**
     * Processes multiple assets in batch for efficiency.
     *
     * @param assetContents List of asset content strings to process.
     * @param mlConfig The ML configuration to use.
     * @return List of LLM responses corresponding to each input.
     * @throws Exception if there is an error during LLM interaction.
     */
    List<LLMResponse> batchSuggestLabels(List<String> assetContents, MLConfigRequest mlConfig) throws Exception;

    /**
     * Validates that the ML configuration is compatible with this LLM client.
     *
     * @param mlConfig The ML configuration to validate.
     * @return true if the configuration is valid for this client, false otherwise.
     */
    boolean validateConfiguration(MLConfigRequest mlConfig);

    /**
     * Gets the capabilities of this LLM client.
     *
     * @return A map of capabilities (e.g., "maxTokens", "supportsBatch", "supportsConfidence").
     */
    Map<String, Object> getCapabilities();

    /**
     * Tests the connection to the LLM provider with the given configuration.
     *
     * @param mlConfig The ML configuration to test.
     * @return true if the connection is successful, false otherwise.
     */
    boolean testConnection(MLConfigRequest mlConfig);
} 