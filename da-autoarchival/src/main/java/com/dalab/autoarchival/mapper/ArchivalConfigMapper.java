package com.dalab.autoarchival.mapper;

import com.dalab.autoarchival.dto.ArchivalConfigDTO;
import com.dalab.autoarchival.model.ArchivalConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for converting between ArchivalConfigEntity and ArchivalConfigDTO.
 */
@Mapper
public interface ArchivalConfigMapper {
    
    ArchivalConfigMapper INSTANCE = Mappers.getMapper(ArchivalConfigMapper.class);
    
    // Methods expected by the service implementation
    ArchivalConfigDTO toDto(ArchivalConfigEntity entity);
    void updateEntityFromDto(ArchivalConfigDTO dto, @MappingTarget ArchivalConfigEntity entity);
    
    // Original methods
    ArchivalConfigDTO toDTO(ArchivalConfigEntity entity);
    ArchivalConfigEntity toEntity(ArchivalConfigDTO dto);
    
} 