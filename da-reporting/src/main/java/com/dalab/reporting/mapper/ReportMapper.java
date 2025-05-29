package com.dalab.reporting.mapper;

import com.dalab.reporting.dto.GeneratedReportOutputDTO;
import com.dalab.reporting.dto.ReportDefinitionDTO;
import com.dalab.reporting.model.GeneratedReport;
import com.dalab.reporting.model.ReportDefinition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    ReportMapper INSTANCE = Mappers.getMapper(ReportMapper.class);

    // ReportDefinition Mappings
    ReportDefinitionDTO toDTO(ReportDefinition entity);
    ReportDefinition toEntity(ReportDefinitionDTO dto);
    List<ReportDefinitionDTO> toDTOList(List<ReportDefinition> entityList);

    // GeneratedReport Mappings
    @Mapping(source = "reportDefinition.reportKey", target = "reportKey")
    @Mapping(source = "reportDefinition.displayName", target = "reportDisplayName")
    GeneratedReportOutputDTO toDTO(GeneratedReport entity);
    List<GeneratedReportOutputDTO> toGeneratedReportDTOList(List<GeneratedReport> entityList);

    // We typically don't map from GeneratedReportOutputDTO back to GeneratedReport entity directly,
    // as creation/update paths for GeneratedReport are usually more complex and handled by services.
} 