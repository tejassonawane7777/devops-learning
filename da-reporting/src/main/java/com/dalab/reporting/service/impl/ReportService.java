package com.dalab.reporting.service.impl;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dalab.reporting.common.exception.BadRequestException;
import com.dalab.reporting.common.exception.ResourceNotFoundException;
import com.dalab.reporting.dto.GeneratedReportOutputDTO;
import com.dalab.reporting.dto.ReportDefinitionDTO;
import com.dalab.reporting.dto.ReportGenerationRequestDTO;
import com.dalab.reporting.mapper.ReportMapper;
import com.dalab.reporting.model.GeneratedReport;
import com.dalab.reporting.model.ReportDefinition;
import com.dalab.reporting.model.ReportStatus;
import com.dalab.reporting.repository.GeneratedReportRepository;
import com.dalab.reporting.repository.ReportDefinitionRepository;
import com.dalab.reporting.service.IReportService;

@Service
public class ReportService implements IReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final ReportDefinitionRepository reportDefinitionRepository;
    private final GeneratedReportRepository generatedReportRepository;
    private final ReportMapper reportMapper;
    // In a real app, this might be a ApplicationEventPublisher to trigger async job via Spring Events
    // private final ApplicationEventPublisher eventPublisher;

    public ReportService(ReportDefinitionRepository reportDefinitionRepository,
                        GeneratedReportRepository generatedReportRepository,
                        ReportMapper reportMapper) {
        this.reportDefinitionRepository = reportDefinitionRepository;
        this.generatedReportRepository = generatedReportRepository;
        this.reportMapper = reportMapper;
    }

    @Override
    @Transactional
    public ReportDefinitionDTO createReportDefinition(ReportDefinitionDTO reportDefinitionDTO) {
        if (reportDefinitionRepository.findByReportKey(reportDefinitionDTO.getReportKey()).isPresent()) {
            throw new BadRequestException("Report definition with key '" + reportDefinitionDTO.getReportKey() + "' already exists.");
        }
        ReportDefinition entity = reportMapper.toEntity(reportDefinitionDTO);
        entity.setEnabled(true); // Default to enabled
        return reportMapper.toDTO(reportDefinitionRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDefinitionDTO getReportDefinitionById(UUID id) {
        return reportDefinitionRepository.findById(id)
                .map(reportMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDefinitionDTO getReportDefinitionByKey(String reportKey) {
        return reportDefinitionRepository.findByReportKey(reportKey)
                .map(reportMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "reportKey", reportKey));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportDefinitionDTO> getAllReportDefinitions(Pageable pageable) {
        return reportDefinitionRepository.findAll(pageable).map(reportMapper::toDTO);
    }

    @Override
    @Transactional
    public ReportDefinitionDTO updateReportDefinition(UUID id, ReportDefinitionDTO reportDefinitionDTO) {
        ReportDefinition existingDefinition = reportDefinitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "id", id));

        // Check if reportKey is being changed and if it conflicts
        if (!existingDefinition.getReportKey().equals(reportDefinitionDTO.getReportKey()) &&
                reportDefinitionRepository.findByReportKey(reportDefinitionDTO.getReportKey()).isPresent()) {
            throw new BadRequestException("Report definition with key '" + reportDefinitionDTO.getReportKey() + "' already exists.");
        }

        existingDefinition.setReportKey(reportDefinitionDTO.getReportKey());
        existingDefinition.setDisplayName(reportDefinitionDTO.getDisplayName());
        existingDefinition.setDescription(reportDefinitionDTO.getDescription());
        existingDefinition.setDefaultParameters(reportDefinitionDTO.getDefaultParameters());
        existingDefinition.setDefaultScheduleCron(reportDefinitionDTO.getDefaultScheduleCron());
        existingDefinition.setEnabled(reportDefinitionDTO.isEnabled());

        return reportMapper.toDTO(reportDefinitionRepository.save(existingDefinition));
    }

    @Override
    @Transactional
    public void deleteReportDefinition(UUID id) {
        if (!reportDefinitionRepository.existsById(id)) {
            throw new ResourceNotFoundException("ReportDefinition", "id", id);
        }
        // TODO: Add logic to handle existing GeneratedReport instances if a definition is deleted.
        // E.g., mark them as orphaned, disallow new generations, or prevent deletion if reports exist.
        reportDefinitionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public GeneratedReportOutputDTO generateReport(String reportKey, ReportGenerationRequestDTO requestDTO, UUID triggeredByUserId) {
        ReportDefinition reportDefinition = reportDefinitionRepository.findByReportKey(reportKey)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "reportKey", reportKey));
        return createAndQueueReportGeneration(reportDefinition, requestDTO, triggeredByUserId);
    }

    @Override
    @Transactional
    public GeneratedReportOutputDTO generateReport(UUID reportDefinitionId, ReportGenerationRequestDTO requestDTO, UUID triggeredByUserId) {
        ReportDefinition reportDefinition = reportDefinitionRepository.findById(reportDefinitionId)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "id", reportDefinitionId));
        return createAndQueueReportGeneration(reportDefinition, requestDTO, triggeredByUserId);
    }

    private GeneratedReportOutputDTO createAndQueueReportGeneration(ReportDefinition reportDefinition, ReportGenerationRequestDTO requestDTO, UUID triggeredByUserId) {
        if (!reportDefinition.isEnabled()) {
            throw new BadRequestException("Report definition '" + reportDefinition.getReportKey() + "' is disabled.");
        }

        GeneratedReport generatedReport = new GeneratedReport();
        generatedReport.setReportDefinition(reportDefinition);
        generatedReport.setStatus(ReportStatus.PENDING);
        generatedReport.setRequestedByUserId(triggeredByUserId);
        generatedReport.setRequestedAt(Instant.now());

        Map<String, Object> effectiveParams = new HashMap<>();
        if (reportDefinition.getDefaultParameters() != null) {
            effectiveParams.putAll(reportDefinition.getDefaultParameters());
        }
        if (requestDTO != null && requestDTO.getParameters() != null) {
            effectiveParams.putAll(requestDTO.getParameters());
        }
        generatedReport.setGenerationParameters(effectiveParams);

        GeneratedReport savedReport = generatedReportRepository.save(generatedReport);
        log.info("Queued report generation for reportKey: {}, generatedReportId: {}", reportDefinition.getReportKey(), savedReport.getId());

        // Trigger asynchronous processing of the report
        // This could be publishing an event, sending a message to a queue, or calling an @Async method directly.
        processReportGenerationJobAsync(savedReport.getId(), reportDefinition.getReportKey(), effectiveParams);

        return reportMapper.toDTO(savedReport);
    }

    @Async("taskExecutor") // Assuming a TaskExecutor bean is configured for async tasks
    public void processReportGenerationJobAsync(UUID generatedReportId, String reportKey, Map<String, Object> parameters) {
        log.info("Starting asynchronous processing for generatedReportId: {}, reportKey: {}", generatedReportId, reportKey);
        GeneratedReport report = generatedReportRepository.findById(generatedReportId)
                .orElseThrow(() -> new ResourceNotFoundException("GeneratedReport", "id", generatedReportId)); // Should not happen if just saved

        report.setStatus(ReportStatus.GENERATING);
        report.setStartedAt(Instant.now());
        generatedReportRepository.save(report);

        try {
            // Simulate report generation logic based on reportKey
            // In a real application, this would involve fetching data from Kafka, other services (via Feign), DB, etc.
            // and then compiling it into the reportContent.
            log.info("Simulating report generation for: {} with params: {}", reportKey, parameters);
            Thread.sleep(5000); // Simulate work

            String reportContent = "Report content for " + reportKey + " generated at " + Instant.now() + " with params: " + parameters.toString();
            // For complex reports, content could be JSON, CSV, or a link to a file.
            // Example for JSON:
            // Map<String, Object> jsonData = new HashMap<>();
            // jsonData.put("title", "Sample Report: " + reportKey);
            // jsonData.put("dataPoints", List.of(1,2,3,4,5));
            // reportContent = new ObjectMapper().writeValueAsString(jsonData);

            report.setReportContent(reportContent);
            report.setStatus(ReportStatus.COMPLETED);
        } catch (Exception e) {
            log.error("Error during report generation for ID {}: {}", generatedReportId, e.getMessage(), e);
            report.setStatus(ReportStatus.FAILED);
            report.setFailureReason(e.getMessage());
        } finally {
            report.setCompletedAt(Instant.now());
            generatedReportRepository.save(report);
            log.info("Finished processing for generatedReportId: {}. Status: {}", generatedReportId, report.getStatus());
            // TODO: Trigger notifications if configured (e.g., on completion or failure)
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GeneratedReportOutputDTO getGeneratedReportById(UUID generatedReportId) {
        return generatedReportRepository.findById(generatedReportId)
                .map(reportMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("GeneratedReport", "id", generatedReportId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GeneratedReportOutputDTO> getGeneratedReportsByReportKey(String reportKey, Pageable pageable) {
        ReportDefinition reportDefinition = reportDefinitionRepository.findByReportKey(reportKey)
                .orElseThrow(() -> new ResourceNotFoundException("ReportDefinition", "reportKey", reportKey));
        return generatedReportRepository.findByReportDefinition(reportDefinition, pageable).map(reportMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GeneratedReportOutputDTO> getAllGeneratedReports(Pageable pageable) {
        return generatedReportRepository.findAll(pageable).map(reportMapper::toDTO);
    }

    @Override
    @Transactional
    public GeneratedReportOutputDTO regenerateReport(UUID reportId, UUID triggeredByUserId) {
        GeneratedReport existingReport = generatedReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("GeneratedReport", "id", reportId));
        
        // Create a new report generation based on the existing report's definition
        return createAndQueueReportGeneration(existingReport.getReportDefinition(), null, triggeredByUserId);
    }
} 