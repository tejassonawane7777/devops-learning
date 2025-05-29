package com.dalab.autocompliance.model.repository;

import com.dalab.autocompliance.model.entity.ComplianceReportDefinitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComplianceReportDefinitionRepository extends JpaRepository<ComplianceReportDefinitionEntity, String> {
    // String is the type of the ID (reportType)

    Optional<ComplianceReportDefinitionEntity> findByReportTypeIgnoreCase(String reportType);

    boolean existsByReportTypeIgnoreCase(String reportType);
} 