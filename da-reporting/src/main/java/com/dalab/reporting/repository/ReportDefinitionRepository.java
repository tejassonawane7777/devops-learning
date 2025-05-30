package com.dalab.reporting.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.dalab.reporting.model.ReportDefinition;

@Repository
public interface ReportDefinitionRepository extends JpaRepository<ReportDefinition, UUID>, JpaSpecificationExecutor<ReportDefinition> {
    Optional<ReportDefinition> findByReportKey(String reportKey);
} 