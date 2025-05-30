package com.dalab.adminservice.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import com.dalab.adminservice.dto.ServiceConfigDTO;
import com.dalab.adminservice.model.ServiceConfigEntity;

/**
 * Mapper interface for converting between ServiceConfigEntity and ServiceConfigDTO.
 */
@Mapper
public interface ServiceConfigMapper {

    ServiceConfigMapper INSTANCE = Mappers.getMapper(ServiceConfigMapper.class);

    ServiceConfigDTO toDto(ServiceConfigEntity entity);

    List<ServiceConfigDTO> toDtoList(List<ServiceConfigEntity> entities);

    @Mapping(target = "serviceId", ignore = true)
    void updateEntityFromDto(ServiceConfigDTO dto, @MappingTarget ServiceConfigEntity entity);
    
    ServiceConfigEntity toEntity(ServiceConfigDTO dto);
} 