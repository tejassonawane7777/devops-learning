package com.dalab.adminservice.mapper;

import com.dalab.adminservice.dto.ServiceConfigDTO;
import com.dalab.adminservice.model.ServiceConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ServiceConfigMapper {

    ServiceConfigDTO toDto(ServiceConfigEntity entity);

    List<ServiceConfigDTO> toDtoList(List<ServiceConfigEntity> entities);

    // serviceId is the PK and should not be updatable from DTO once set.
    @Mapping(target = "serviceId", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(ServiceConfigDTO dto, @MappingTarget ServiceConfigEntity entity);
    
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ServiceConfigEntity toEntity(ServiceConfigDTO dto);
} 