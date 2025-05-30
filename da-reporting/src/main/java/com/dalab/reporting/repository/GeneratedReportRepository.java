package com.dalab.reporting.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.dalab.reporting.model.GeneratedReport;
import com.dalab.reporting.model.ReportDefinition;
import com.dalab.reporting.model.ReportStatus;

@Repository
public interface GeneratedReportRepository extends JpaRepository<GeneratedReport, UUID>, JpaSpecificationExecutor<GeneratedReport> {
    Page<GeneratedReport> findByReportDefinition(ReportDefinition reportDefinition, Pageable pageable);
    Page<GeneratedReport> findByStatus(ReportStatus status, Pageable pageable);
    Page<GeneratedReport> findByRequestedByUserId(UUID userId, Pageable pageable);
} 