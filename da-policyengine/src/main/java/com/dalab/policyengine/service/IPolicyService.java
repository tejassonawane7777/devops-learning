package com.dalab.policyengine.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.policyengine.dto.PolicyInputDTO;
import com.dalab.policyengine.dto.PolicyOutputDTO;
import com.dalab.policyengine.dto.PolicySummaryDTO;

public interface IPolicyService {
    Page<PolicySummaryDTO> getAllPolicies(Pageable pageable, String status, String nameContains);
    PolicyOutputDTO getPolicyById(UUID policyId);
    PolicyOutputDTO createPolicy(PolicyInputDTO policyInputDTO, UUID creatorUserId);
    PolicyOutputDTO updatePolicy(UUID policyId, PolicyInputDTO policyInputDTO, UUID updaterUserId);
    void deletePolicy(UUID policyId);
} 