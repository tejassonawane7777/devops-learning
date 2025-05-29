package com.dalab.autolabel.service;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import java.util.List;

/**
 * Service interface for integrating with various LLM clients.
 */
public interface ILLMIntegrationService {

    /**
     * Suggests labels for a given asset content using the configured LLM.
     *
     * @param assetContent The content or metadata of the asset to label.
     * @param mlConfig The ML configuration specifying which LLM to use and its parameters.
     * @return A list of suggested labels.
     * @throws Exception if there is an error during LLM interaction or if the client is not found.
     */
    List<String> suggestLabelsForAsset(String assetContent, MLConfigRequest mlConfig) throws Exception;

} 