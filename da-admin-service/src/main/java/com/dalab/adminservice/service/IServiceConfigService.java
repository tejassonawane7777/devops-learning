package com.dalab.adminservice.service;

import com.dalab.adminservice.dto.ServiceConfigDTO;

import java.util.List;
import java.util.Optional;

public interface IServiceConfigService {
    List<ServiceConfigDTO> getAllServiceConfigs();
    Optional<ServiceConfigDTO> getServiceConfigById(String serviceId);
    ServiceConfigDTO createServiceConfig(ServiceConfigDTO serviceConfigDTO);
    ServiceConfigDTO updateServiceConfig(String serviceId, ServiceConfigDTO serviceConfigDTO);
    // No delete operation defined for now, services are typically not "deleted" but maybe disabled.
} 