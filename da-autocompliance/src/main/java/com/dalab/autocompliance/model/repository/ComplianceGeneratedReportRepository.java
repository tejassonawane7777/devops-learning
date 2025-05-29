package com.dalab.autocompliance.model.repository;

import com.dalab.autocompliance.model.entity.ComplianceGeneratedReportEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceGeneratedReportRepository extends JpaRepository<ComplianceGeneratedReportEntity, String> {
    // String is the type of the ID (reportId)

    Page<ComplianceGeneratedReportEntity> findByReportTypeIgnoreCase(String reportType, Pageable pageable);

    // Example of a query that might be needed to get asset status (though this is complex for JSONB)
    // This is a conceptual query; actual JSONB querying capabilities depend heavily on the database (e.g., PostgreSQL).
    // It's often better to process this in the service layer after fetching relevant reports, 
    // or use a dedicated search index if performance is critical.
    @Query(value = "SELECT cgr.* FROM compliance_generated_reports cgr " +
                   "WHERE EXISTS (SELECT 1 FROM jsonb_array_elements(cgr.findings_data) AS finding " +
                                 "WHERE finding ->> 'assetId' = :assetId)",
           nativeQuery = true)
    List<ComplianceGeneratedReportEntity> findReportsContainingAssetId(@Param("assetId") String assetId);
} 