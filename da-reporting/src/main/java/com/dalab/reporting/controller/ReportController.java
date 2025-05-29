package com.dalab.reporting.controller;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.security.core.annotation.AuthenticationPrincipal; 
// import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.dalab.reporting.dto.GeneratedReportOutputDTO;
import com.dalab.reporting.dto.ReportDefinitionDTO;
import com.dalab.reporting.dto.ReportGenerationRequestDTO;
import com.dalab.reporting.security.SecurityUtils;
import com.dalab.reporting.service.IReportService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reporting")
@RequiredArgsConstructor
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final IReportService reportService;

    // --- Report Definitions --- 

    @PostMapping("/definitions")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('SCOPE_manage:reports')")
    public ResponseEntity<ReportDefinitionDTO> createReportDefinition(@Valid @RequestBody ReportDefinitionDTO reportDefinitionDTO) {
        return new ResponseEntity<>(reportService.createReportDefinition(reportDefinitionDTO), HttpStatus.CREATED);
    }

    @GetMapping("/definitions/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReportDefinitionDTO> getReportDefinitionById(@PathVariable UUID id) {
        return ResponseEntity.ok(reportService.getReportDefinitionById(id));
    }

    @GetMapping("/definitions/key/{reportKey}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReportDefinitionDTO> getReportDefinitionByKey(@PathVariable String reportKey) {
        return ResponseEntity.ok(reportService.getReportDefinitionByKey(reportKey));
    }

    @GetMapping("/definitions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<ReportDefinitionDTO>> getAllReportDefinitions(Pageable pageable) {
        return ResponseEntity.ok(reportService.getAllReportDefinitions(pageable));
    }

    @PutMapping("/definitions/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('SCOPE_manage:reports')")
    public ResponseEntity<ReportDefinitionDTO> updateReportDefinition(@PathVariable UUID id, @Valid @RequestBody ReportDefinitionDTO reportDefinitionDTO) {
        return ResponseEntity.ok(reportService.updateReportDefinition(id, reportDefinitionDTO));
    }

    @DeleteMapping("/definitions/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('SCOPE_manage:reports')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReportDefinition(@PathVariable UUID id) {
        reportService.deleteReportDefinition(id);
    }

    // --- Report Generation & Retrieval --- 

    @PostMapping("/key/{reportKey}/generate")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public ResponseEntity<GeneratedReportOutputDTO> generateReport(
            @PathVariable String reportKey,
            @RequestBody(required = false) ReportGenerationRequestDTO requestDTO) {
        log.info("REST request to generate report: {}", reportKey);
        UUID userId = SecurityUtils.getAuthenticatedUserId();
        GeneratedReportOutputDTO generatedReport = reportService.generateReport(reportKey, requestDTO, userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(generatedReport);
    }

    @PostMapping("/id/{id}/generate")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ANALYST')")
    public ResponseEntity<GeneratedReportOutputDTO> regenerateReport(@PathVariable UUID id) {
        log.info("REST request to regenerate report: {}", id);
        UUID userId = SecurityUtils.getAuthenticatedUserId();
        GeneratedReportOutputDTO generatedReport = reportService.regenerateReport(id, userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(generatedReport);
    }

    @GetMapping("/reports/jobs/{generatedReportId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeneratedReportOutputDTO> getGeneratedReportStatus(@PathVariable UUID generatedReportId) {
        // This DTO contains status, content (if ready), etc.
        return ResponseEntity.ok(reportService.getGeneratedReportById(generatedReportId));
    }
    
    @GetMapping("/reports/key/{reportKey}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<GeneratedReportOutputDTO>> getGeneratedReportsByReportKey(@PathVariable String reportKey, Pageable pageable) {
        return ResponseEntity.ok(reportService.getGeneratedReportsByReportKey(reportKey, pageable));
    }

    @GetMapping("/reports")
    @PreAuthorize("isAuthenticated()") // Might restrict further based on roles for seeing ALL reports
    public ResponseEntity<Page<GeneratedReportOutputDTO>> getAllGeneratedReports(Pageable pageable) {
        return ResponseEntity.ok(reportService.getAllGeneratedReports(pageable));
    }
} 