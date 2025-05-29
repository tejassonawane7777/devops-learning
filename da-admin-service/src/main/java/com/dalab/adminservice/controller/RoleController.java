package com.dalab.adminservice.controller;

import com.dalab.adminservice.dto.RoleDTO;
import com.dalab.adminservice.service.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/roles")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "APIs for viewing available roles.")
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final IRoleService roleService;

    @GetMapping
    @Operation(summary = "Get all available realm roles",
               description = "Retrieves a list of all available roles in the configured Keycloak realm.",
               responses = @ApiResponse(responseCode = "200", description = "Successfully retrieved roles"))
    public ResponseEntity<List<RoleDTO>> getAllRealmRoles() {
        return ResponseEntity.ok(roleService.getAllRealmRoles());
    }
} 