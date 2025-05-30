package com.dalab.autocompliance.model.mapper;

import com.dalab.autocompliance.dto.ReportJobStatusDTO;
import com.dalab.autocompliance.dto.ReportGenerationRequestDTO; // For mapping parameters
import com.dalab.autocompliance.model.entity.ComplianceReportJobEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.Map;
import java.util.List;

/**
 * Mapper interface for converting between ComplianceReportJobEntity and DTOs.
 */
@Mapper
public interface ComplianceReportJobMapper {

    ComplianceReportJobMapper INSTANCE = Mappers.getMapper(ComplianceReportJobMapper.class);

    // From Entity to DTO (ReportJobStatusDTO)
    @Mapping(target = "reportId", ignore = true)
    @Mapping(target = "downloadLink", ignore = true)
    ReportJobStatusDTO toDto(ComplianceReportJobEntity entity);

    List<ReportJobStatusDTO> toDtoList(List<ComplianceReportJobEntity> entities);

    // From DTO (ReportGenerationRequestDTO for submission) to Entity
    // Note: JobId will be set in service. Status will be set. reportId will be null initially.
    @Mapping(source = "dto.parameters", target = "generationParameters") // Map<String, Object> to Map<String, Object>
    @Mapping(target = "jobId", ignore = true) // Set by service
    @Mapping(target = "status", ignore = true) // Set by service
    @Mapping(target = "submittedAt", ignore = true) // Set by service or DB default
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "message", ignore = true)
    @Mapping(target = "generatedReportId", ignore = true)
    ComplianceReportJobEntity fromGenerationRequest(ReportGenerationRequestDTO dto, String reportType);

} 