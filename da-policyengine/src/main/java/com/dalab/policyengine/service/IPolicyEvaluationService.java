package com.dalab.policyengine.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.policyengine.dto.PolicyEvaluationOutputDTO;
import com.dalab.policyengine.dto.PolicyEvaluationRequestDTO;
import com.dalab.policyengine.dto.PolicyEvaluationSummaryDTO;
import com.dalab.policyengine.event.AssetChangeEvent;

public interface IPolicyEvaluationService {

    PolicyEvaluationOutputDTO evaluatePolicyForAsset(UUID policyId, PolicyEvaluationRequestDTO evaluationRequest, UUID triggeredByUserId);

    Page<PolicyEvaluationSummaryDTO> getPolicyEvaluations(Pageable pageable, UUID policyId, String targetAssetId, String status);

    PolicyEvaluationOutputDTO getPolicyEvaluationById(UUID evaluationId);

    // Internal method for Kafka consumer or scheduled tasks
    void evaluatePolicyForAssetInternal(AssetChangeEvent assetChangeEvent, UUID eventInitiatorId);
} 