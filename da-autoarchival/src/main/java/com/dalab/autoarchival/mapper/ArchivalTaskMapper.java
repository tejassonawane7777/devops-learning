package com.dalab.autoarchival.mapper;

import com.dalab.autoarchival.dto.ArchivalTaskStatusDTO;
import com.dalab.autoarchival.dto.ArchivalTaskResponse;
import com.dalab.autoarchival.dto.ArchivalTaskRequest;
import com.dalab.autoarchival.dto.RestoreRequestDTO;
import com.dalab.autoarchival.model.ArchivalTaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for converting between ArchivalTaskEntity and DTOs.
 */
@Mapper
public interface ArchivalTaskMapper {
    
    ArchivalTaskMapper INSTANCE = Mappers.getMapper(ArchivalTaskMapper.class);
    
    // Methods expected by the service implementation
    ArchivalTaskEntity requestToEntity(ArchivalTaskRequest request);
    ArchivalTaskResponse entityToTaskResponse(ArchivalTaskEntity entity);
    ArchivalTaskStatusDTO entityToStatusDTO(ArchivalTaskEntity entity);
    ArchivalTaskEntity.RestoreRequestData restoreRequestDtoToData(RestoreRequestDTO dto);
    
    // Original methods
    ArchivalTaskStatusDTO toStatusDTO(ArchivalTaskEntity entity);
    ArchivalTaskResponse toResponseDTO(ArchivalTaskEntity entity);
    
} 