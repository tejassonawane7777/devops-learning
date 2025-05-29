package com.dalab.autocompliance.model.repository;

import com.dalab.autocompliance.model.entity.ComplianceReportJobEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceReportJobRepository extends JpaRepository<ComplianceReportJobEntity, String> {
    // String is the type of the ID (jobId)

    Page<ComplianceReportJobEntity> findByReportTypeIgnoreCase(String reportType, Pageable pageable);
    
    List<ComplianceReportJobEntity> findByStatusIn(List<String> statuses); // For finding active jobs etc.
} 