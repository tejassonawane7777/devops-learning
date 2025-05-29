package com.dalab.autocompliance.model.repository;

import com.dalab.autocompliance.model.entity.ComplianceControlEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplianceControlRepository extends JpaRepository<ComplianceControlEntity, String>, JpaSpecificationExecutor<ComplianceControlEntity> {
    // String is the type of the ID (controlId)

    Optional<ComplianceControlEntity> findByControlIdIgnoreCase(String controlId);

    List<ComplianceControlEntity> findByEnabledTrue();

    List<ComplianceControlEntity> findBySeverityIgnoreCaseAndEnabledTrue(String severity);

    // JpaSpecificationExecutor allows for dynamic queries based on criteria, useful for filtering controls
} 