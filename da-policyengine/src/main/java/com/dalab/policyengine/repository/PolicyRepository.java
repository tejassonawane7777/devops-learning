package com.dalab.policyengine.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.dalab.policyengine.model.Policy;
import com.dalab.policyengine.model.PolicyStatus;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, UUID>, JpaSpecificationExecutor<Policy> {
    Optional<Policy> findByName(String name);
    List<Policy> findByStatus(PolicyStatus status);
} 