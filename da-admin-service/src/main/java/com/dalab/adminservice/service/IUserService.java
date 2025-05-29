package com.dalab.adminservice.service;

import com.dalab.adminservice.dto.UserDTO;
import org.keycloak.representations.idm.RoleRepresentation;

import java.util.List;
import java.util.Optional;

public interface IUserService {
    List<UserDTO> getAllUsers(Integer firstResult, Integer maxResults);
    Optional<UserDTO> getUserById(String userId);
    Optional<UserDTO> getUserByUsername(String username);
    UserDTO createUser(UserDTO userDTO);
    UserDTO updateUser(String userId, UserDTO userDTO);
    void deleteUser(String userId);
    void assignRealmRolesToUser(String userId, List<String> roleNames);
    List<RoleRepresentation> getAvailableRealmRoles(); // Helper to get roles for UI
    List<RoleRepresentation> getUserRealmRoles(String userId);
} 