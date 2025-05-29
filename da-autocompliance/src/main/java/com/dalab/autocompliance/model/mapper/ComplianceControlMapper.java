package com.dalab.autocompliance.model.mapper;

import com.dalab.autocompliance.dto.ComplianceControlDTO;
import com.dalab.autocompliance.model.entity.ComplianceControlEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ComplianceControlMapper {

    ComplianceControlMapper INSTANCE = Mappers.getMapper(ComplianceControlMapper.class);

    ComplianceControlDTO toDto(ComplianceControlEntity entity);

    ComplianceControlEntity toEntity(ComplianceControlDTO dto);

    List<ComplianceControlDTO> toDtoList(List<ComplianceControlEntity> entities);

    List<ComplianceControlEntity> toEntityList(List<ComplianceControlDTO> dtos);
} 