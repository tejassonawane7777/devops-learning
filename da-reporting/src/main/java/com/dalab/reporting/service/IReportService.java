package com.dalab.reporting.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.reporting.dto.GeneratedReportOutputDTO;
import com.dalab.reporting.dto.ReportDefinitionDTO;
import com.dalab.reporting.dto.ReportGenerationRequestDTO;

public interface IReportService {

    // Report Definition Management
    ReportDefinitionDTO createReportDefinition(ReportDefinitionDTO reportDefinitionDTO);
    ReportDefinitionDTO getReportDefinitionById(UUID id);
    ReportDefinitionDTO getReportDefinitionByKey(String reportKey);
    Page<ReportDefinitionDTO> getAllReportDefinitions(Pageable pageable);
    ReportDefinitionDTO updateReportDefinition(UUID id, ReportDefinitionDTO reportDefinitionDTO);
    void deleteReportDefinition(UUID id);

    // Report Generation & Retrieval
    GeneratedReportOutputDTO generateReport(String reportKey, ReportGenerationRequestDTO requestDTO, UUID triggeredByUserId);
    GeneratedReportOutputDTO generateReport(UUID reportDefinitionId, ReportGenerationRequestDTO requestDTO, UUID triggeredByUserId);
    GeneratedReportOutputDTO regenerateReport(UUID reportId, UUID triggeredByUserId);
    GeneratedReportOutputDTO getGeneratedReportById(UUID generatedReportId);
    Page<GeneratedReportOutputDTO> getGeneratedReportsByReportKey(String reportKey, Pageable pageable);
    Page<GeneratedReportOutputDTO> getAllGeneratedReports(Pageable pageable);
    // TODO: Add methods for querying generated reports by status, user, date range, etc.

    // Internal method for scheduled or event-triggered generation (implementation detail)
    // void processReportGenerationJob(UUID generatedReportId);
} 