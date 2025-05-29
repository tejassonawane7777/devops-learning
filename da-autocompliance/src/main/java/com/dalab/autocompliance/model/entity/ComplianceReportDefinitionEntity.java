package com.dalab.autocompliance.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "compliance_report_definitions")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceReportDefinitionEntity extends AbstractAuditableEntity {

    @Id
    @Column(nullable = false, unique = true, length = 100)
    private String reportType; // e.g., "cis-gcp-foundations-v1.3"

    @Column(nullable = false, length = 255)
    private String displayName;

    @Lob
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;

    @Column(length = 50)
    private String version;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_def_frameworks", joinColumns = @JoinColumn(name = "report_type"))
    @Column(name = "framework_name")
    private List<String> applicableComplianceFrameworks;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_def_asset_types", joinColumns = @JoinColumn(name = "report_type"))
    @Column(name = "asset_type")
    private List<String> targetAssetTypes;

    // Storing parameter definitions (name and type, e.g., "gcpProjectId": "string")
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> generationParametersDefinition; // Renamed for clarity from DTO's 'generationParameters'

    @Column(length = 512)
    private String detailsLink;
} 