package com.dalab.adminservice.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dalab.adminservice.dto.ServiceConfigDTO;
import com.dalab.adminservice.exception.NotFoundException;
import com.dalab.adminservice.mapper.ServiceConfigMapper;
import com.dalab.adminservice.model.ServiceConfigEntity;
import com.dalab.adminservice.repository.ServiceConfigRepository;
import com.dalab.adminservice.service.IServiceConfigService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for managing service configurations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ServiceConfigServiceImpl implements IServiceConfigService {

    private final ServiceConfigRepository serviceConfigRepository;
    private final ServiceConfigMapper serviceConfigMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceConfigDTO> getAllServiceConfigs() {
        log.debug("Retrieving all service configurations");
        List<ServiceConfigEntity> entities = serviceConfigRepository.findAll();
        return serviceConfigMapper.toDtoList(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ServiceConfigDTO> getServiceConfigById(String serviceId) {
        log.debug("Retrieving service configuration for service: {}", serviceId);
        return serviceConfigRepository.findByServiceId(serviceId)
                .map(serviceConfigMapper::toDto);
    }

    @Override
    public ServiceConfigDTO createServiceConfig(ServiceConfigDTO serviceConfigDTO) {
        log.debug("Creating new service configuration for service: {}", serviceConfigDTO.getServiceId());
        ServiceConfigEntity entity = serviceConfigMapper.toEntity(serviceConfigDTO);
        ServiceConfigEntity savedEntity = serviceConfigRepository.save(entity);
        return serviceConfigMapper.toDto(savedEntity);
    }

    @Override
    public ServiceConfigDTO updateServiceConfig(String serviceId, ServiceConfigDTO serviceConfigDTO) {
        log.debug("Updating service configuration for service: {}", serviceId);
        ServiceConfigEntity existingEntity = serviceConfigRepository.findByServiceId(serviceId)
                .orElseThrow(() -> new NotFoundException("Service configuration not found for service: " + serviceId));
        
        serviceConfigMapper.updateEntityFromDto(serviceConfigDTO, existingEntity);
        ServiceConfigEntity updatedEntity = serviceConfigRepository.save(existingEntity);
        return serviceConfigMapper.toDto(updatedEntity);
    }
} 