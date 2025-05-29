package com.dalab.adminservice.mapper;

import com.dalab.adminservice.dto.RoleDTO;
import org.keycloak.representations.idm.RoleRepresentation;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface RoleMapper {

    RoleDTO toDto(RoleRepresentation roleRepresentation);

    List<RoleDTO> toDtoList(List<RoleRepresentation> roleRepresentations);
} 