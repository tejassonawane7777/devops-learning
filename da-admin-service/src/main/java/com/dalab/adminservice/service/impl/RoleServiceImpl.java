package com.dalab.adminservice.service.impl;

import com.dalab.adminservice.dto.RoleDTO;
import com.dalab.adminservice.exception.KeycloakAdminException;
import com.dalab.adminservice.mapper.RoleMapper;
import com.dalab.adminservice.service.IRoleService;
import jakarta.ws.rs.WebApplicationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements IRoleService {

    private final Keycloak keycloakAdminClient;
    private final RoleMapper roleMapper;

    @Value("${keycloak.realm}")
    private String realmName;

    private RealmResource getRealmResource() {
        return keycloakAdminClient.realm(realmName);
    }

    @Override
    public List<RoleDTO> getAllRealmRoles() {
        log.debug("Fetching all available realm roles from Keycloak realm: {}", realmName);
        try {
            List<RoleRepresentation> roleRepresentations = getRealmResource().roles().list();
            return roleMapper.toDtoList(roleRepresentations);
        } catch (WebApplicationException e) {
            log.error("Keycloak admin error fetching available realm roles: {}", e.getMessage(), e);
            throw new KeycloakAdminException("Error fetching available realm roles: " + e.getMessage(), e);
        }
    }
} 