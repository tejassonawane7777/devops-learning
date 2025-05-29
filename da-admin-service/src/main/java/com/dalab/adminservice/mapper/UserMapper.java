package com.dalab.adminservice.mapper;

import com.dalab.adminservice.dto.UserDTO;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    @Mapping(target = "roles", source = "realmRoles") // Assuming roles are stored in realmRoles
    UserDTO toDto(UserRepresentation userRepresentation);

    List<UserDTO> toDtoList(List<UserRepresentation> userRepresentations);

    // For creating/updating users in Keycloak
    @Mapping(target = "realmRoles", source = "roles")
    @Mapping(target = "credentials", source = "password", qualifiedByName = "passwordToCredentials")
    UserRepresentation toRepresentation(UserDTO userDTO);

    @Named("passwordToCredentials")
    default List<CredentialRepresentation> passwordToCredentials(String password) {
        if (password == null || password.isEmpty()) {
            return Collections.emptyList();
        }
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false); // Set to true if password reset is required on first login
        return Collections.singletonList(credential);
    }
} 