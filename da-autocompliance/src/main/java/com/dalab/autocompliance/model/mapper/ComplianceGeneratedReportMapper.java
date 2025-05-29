package com.dalab.autocompliance.model.mapper;

import com.dalab.autocompliance.dto.ComplianceReportDTO;
import com.dalab.autocompliance.model.entity.ComplianceGeneratedReportEntity;
import com.dalab.autocompliance.model.entity.ReportFindingData;
import com.dalab.autocompliance.model.entity.ReportSummaryData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ComplianceGeneratedReportMapper {

    ComplianceGeneratedReportMapper INSTANCE = Mappers.getMapper(ComplianceGeneratedReportMapper.class);

    // Entity to DTO
    @Mapping(source = "summaryData", target = "summary")
    @Mapping(source = "findingsData", target = "findings")
    ComplianceReportDTO toDto(ComplianceGeneratedReportEntity entity);

    List<ComplianceReportDTO> toDtoList(List<ComplianceGeneratedReportEntity> entities);

    // DTO to Entity
    @Mapping(source = "summary", target = "summaryData")
    @Mapping(source = "findings", target = "findingsData")
    @Mapping(target = "reportJob", ignore = true) // Typically set separately or via jobId
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    ComplianceGeneratedReportEntity toEntity(ComplianceReportDTO dto);

    // Mappings for nested POJOs (if MapStruct doesn't handle them automatically, which it often does)
    // These might not be strictly necessary if names and types match and MapStruct can infer them.
    ReportSummaryData toReportSummaryData(ComplianceReportDTO.SummaryDTO summaryDTO);
    ComplianceReportDTO.SummaryDTO toSummaryDTO(ReportSummaryData reportSummaryData);

    List<ReportFindingData> toReportFindingDataList(List<ComplianceReportDTO.FindingDTO> findingDTOs);
    List<ComplianceReportDTO.FindingDTO> toFindingDTOList(List<ReportFindingData> reportFindingDataList);
    
    ReportFindingData toReportFindingData(ComplianceReportDTO.FindingDTO findingDTO);
    ComplianceReportDTO.FindingDTO toFindingDTO(ReportFindingData reportFindingData);

} 