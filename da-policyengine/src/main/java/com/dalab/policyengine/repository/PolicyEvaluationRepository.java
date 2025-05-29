package com.dalab.policyengine.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PolicyEvaluationRepository extends JpaRepository<PolicyEvaluation, UUID>, JpaSpecificationExecutor<PolicyEvaluation> {
    Page<PolicyEvaluation> findByPolicyId(UUID policyId, Pageable pageable);
    Page<PolicyEvaluation> findByTargetAssetId(String targetAssetId, Pageable pageable);
    Page<PolicyEvaluation> findByStatus(PolicyEvaluationStatus status, Pageable pageable);
    Page<PolicyEvaluation> findByPolicyIdAndTargetAssetId(UUID policyId, String targetAssetId, Pageable pageable);
} 