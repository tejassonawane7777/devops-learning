package com.dalab.adminservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for service configuration management.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceConfigDTO {
    
    @NotBlank
    private String serviceId;
    
    private String displayName;
    private String description;
    private String version;
    private String endpoint;
    
    @Builder.Default
    private boolean enabled = true;
    
} 