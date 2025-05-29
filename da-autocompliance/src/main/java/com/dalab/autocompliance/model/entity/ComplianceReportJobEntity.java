package com.dalab.autocompliance.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "compliance_report_jobs")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceReportJobEntity extends AbstractAuditableEntity {

    @Id
    @Column(length = 36) // UUID length
    private String jobId;

    @Column(nullable = false, length = 100)
    private String reportType; // Corresponds to ComplianceReportDefinitionEntity.reportType

    @Column(nullable = false, length = 50)
    private String status; // e.g., QUEUED, PROCESSING, COMPLETED_SUCCESS, COMPLETED_FAILURE

    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @Lob
    @Basic(fetch = FetchType.LAZY) // Message could be long, fetch lazily
    private String message; 

    @Column(length = 36) // UUID length, if report is generated
    private String generatedReportId; // Links to ComplianceGeneratedReportEntity.reportId

    // Parameters used for this specific job instance.
    // In DTO this was Map<String, Object>. For DB, JSON is suitable.
    // Consider if complex objects need to be queryable. If so, separate columns or normalized tables might be better.
    // For now, storing as JSONB is a flexible approach.
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> generationParameters;

    @Column(length = 255)
    private String triggeredBy; // User or system that triggered it

    @Column(length = 255)
    private String notificationEmail; // Email for notification
} 