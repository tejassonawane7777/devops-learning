package com.dalab.adminservice.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dalab.adminservice.model.ServiceConfigEntity;

/**
 * Repository interface for ServiceConfig entities
 */
@Repository
public interface ServiceConfigRepository extends JpaRepository<ServiceConfigEntity, UUID> {
    
    /**
     * Find service configuration by service ID
     * @param serviceId the service identifier
     * @return Optional containing the service config if found
     */
    Optional<ServiceConfigEntity> findByServiceId(String serviceId);
} 