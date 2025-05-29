package com.dalab.autocompliance.model.mapper;

import com.dalab.autocompliance.dto.ComplianceReportDefinitionDTO;
import com.dalab.autocompliance.model.entity.ComplianceReportDefinitionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ComplianceReportDefinitionMapper {

    ComplianceReportDefinitionMapper INSTANCE = Mappers.getMapper(ComplianceReportDefinitionMapper.class);

    @Mapping(source = "generationParametersDefinition", target = "generationParameters")
    ComplianceReportDefinitionDTO toDto(ComplianceReportDefinitionEntity entity);

    @Mapping(source = "generationParameters", target = "generationParametersDefinition")
    ComplianceReportDefinitionEntity toEntity(ComplianceReportDefinitionDTO dto);

    List<ComplianceReportDefinitionDTO> toDtoList(List<ComplianceReportDefinitionEntity> entities);

    List<ComplianceReportDefinitionEntity> toEntityList(List<ComplianceReportDefinitionDTO> dtos);
} 