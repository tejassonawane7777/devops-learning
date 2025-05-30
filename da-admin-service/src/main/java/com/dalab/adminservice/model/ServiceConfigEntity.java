package com.dalab.adminservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity for service configuration management.
 */
@Entity
@Table(name = "service_configs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceConfigEntity {
    
    @Id
    @Column(nullable = false, unique = true, length = 100)
    private String serviceId;
    
    @Column(length = 255)
    private String displayName;
    
    @Column(length = 1000)
    private String description;
    
    @Column(length = 50)
    private String version;
    
    @Column(length = 500)
    private String endpoint;
    
    @Builder.Default
    private boolean enabled = true;
    
} 