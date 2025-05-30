package com.dalab.adminservice.service;

import java.util.List;

import com.dalab.adminservice.dto.RoleDTO;

/**
 * Service interface for role management operations.
 */
public interface IRoleService {
    
    /**
     * Get all available realm roles.
     * @return List of role DTOs
     */
    List<RoleDTO> getAllRealmRoles();
    
} 