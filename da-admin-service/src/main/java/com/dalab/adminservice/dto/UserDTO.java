package com.dalab.adminservice.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user management operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    
    private String id;
    
    @NotBlank
    private String username;
    
    @Email
    private String email;
    
    private String firstName;
    private String lastName;
    private String password;
    
    @Builder.Default
    private boolean enabled = true;
    
    private List<String> roles;
    
} 