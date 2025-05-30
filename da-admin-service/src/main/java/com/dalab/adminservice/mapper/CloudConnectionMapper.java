package com.dalab.adminservice.mapper;

import com.dalab.adminservice.dto.CloudConnectionDTO;
import com.dalab.adminservice.model.CloudConnectionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * Mapper interface for converting between CloudConnectionEntity and CloudConnectionDTO.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CloudConnectionMapper {

    CloudConnectionMapper INSTANCE = Mappers.getMapper(CloudConnectionMapper.class);

    // When mapping from Entity to DTO, ignore encryptedCredentials
    @Mapping(target = "sensitiveCredentials", ignore = true)
    CloudConnectionDTO toDto(CloudConnectionEntity entity);

    List<CloudConnectionDTO> toDtoList(List<CloudConnectionEntity> entities);

    // When mapping from DTO to Entity for creation/update, sensitiveCredentials from DTO will be handled by service for encryption
    // The encryptedCredentials field in entity will be set by the service, not directly by mapper from DTO.sensitiveCredentials
    @Mapping(target = "id", ignore = true) // ID is generated or path param
    @Mapping(target = "encryptedCredentials", ignore = true) // Handled by service
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "lastConnectionTestAt", ignore = true) // These are set by the system
    @Mapping(target = "lastConnectionTestStatus", ignore = true)
    void updateEntityFromDto(CloudConnectionDTO dto, @MappingTarget CloudConnectionEntity entity);

    @Mapping(target = "id", ignore = true) // ID is generated
    @Mapping(target = "encryptedCredentials", ignore = true) // Handled by service
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "lastModifiedDate", ignore = true)
    @Mapping(target = "lastConnectionTestAt", ignore = true)
    @Mapping(target = "lastConnectionTestStatus", ignore = true)
    CloudConnectionEntity toEntity(CloudConnectionDTO dto);
} 