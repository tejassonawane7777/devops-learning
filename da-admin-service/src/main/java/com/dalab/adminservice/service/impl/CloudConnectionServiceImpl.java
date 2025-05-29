package com.dalab.adminservice.service.impl;

import com.dalab.adminservice.dto.CloudConnectionDTO;
import com.dalab.adminservice.dto.CloudConnectionTestResultDTO;
import com.dalab.adminservice.exception.ConflictException;
import com.dalab.adminservice.exception.NotFoundException;
import com.dalab.adminservice.mapper.CloudConnectionMapper;
import com.dalab.adminservice.model.CloudConnectionEntity;
import com.dalab.adminservice.repository.CloudConnectionRepository;
import com.dalab.adminservice.service.ICloudConnectionService;
import com.dalab.adminservice.service.IEncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudConnectionServiceImpl implements ICloudConnectionService {

    private final CloudConnectionRepository cloudConnectionRepository;
    private final CloudConnectionMapper cloudConnectionMapper;
    private final IEncryptionService encryptionService; // For encrypting/decrypting sensitiveCredentials

    @Override
    @Transactional(readOnly = true)
    public List<CloudConnectionDTO> getAllCloudConnections() {
        log.debug("Fetching all cloud connections");
        return cloudConnectionMapper.toDtoList(cloudConnectionRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CloudConnectionDTO> getCloudConnectionById(String id) {
        log.debug("Fetching cloud connection by ID: {}", id);
        return cloudConnectionRepository.findById(id)
                .map(cloudConnectionMapper::toDto);
    }

    @Override
    @Transactional
    public CloudConnectionDTO createCloudConnection(CloudConnectionDTO cloudConnectionDTO) {
        log.info("Creating new cloud connection with name: {}", cloudConnectionDTO.getName());
        cloudConnectionRepository.findByName(cloudConnectionDTO.getName()).ifPresent(entity -> {
            throw new ConflictException("Cloud connection with name '" + cloudConnectionDTO.getName() + "' already exists.");
        });

        CloudConnectionEntity entity = cloudConnectionMapper.toEntity(cloudConnectionDTO);
        if (StringUtils.hasText(cloudConnectionDTO.getSensitiveCredentials())) {
            entity.setEncryptedCredentials(encryptionService.encrypt(cloudConnectionDTO.getSensitiveCredentials()));
        }
        CloudConnectionEntity savedEntity = cloudConnectionRepository.save(entity);
        return cloudConnectionMapper.toDto(savedEntity);
    }

    @Override
    @Transactional
    public CloudConnectionDTO updateCloudConnection(String id, CloudConnectionDTO cloudConnectionDTO) {
        log.info("Updating cloud connection with ID: {}", id);
        CloudConnectionEntity existingEntity = cloudConnectionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cloud connection with ID '" + id + "' not found."));

        // Check if name is being changed and if the new name already exists for another entity
        if (StringUtils.hasText(cloudConnectionDTO.getName()) && !existingEntity.getName().equals(cloudConnectionDTO.getName())) {
            cloudConnectionRepository.findByName(cloudConnectionDTO.getName()).ifPresent(entity -> {
                if (!entity.getId().equals(id)) { // If it's not the same entity
                    throw new ConflictException("Cloud connection with name '" + cloudConnectionDTO.getName() + "' already exists.");
                }
            });
        }

        cloudConnectionMapper.updateEntityFromDto(cloudConnectionDTO, existingEntity);
        if (StringUtils.hasText(cloudConnectionDTO.getSensitiveCredentials())) {
            log.debug("Updating encrypted credentials for cloud connection ID: {}", id);
            existingEntity.setEncryptedCredentials(encryptionService.encrypt(cloudConnectionDTO.getSensitiveCredentials()));
        } else {
            // If sensitiveCredentials is null or empty in DTO, it means user doesn't want to update them.
            // If user wants to clear them, an explicit mechanism should be used.
            // For now, we just don't update if it's not provided.
        }

        CloudConnectionEntity updatedEntity = cloudConnectionRepository.save(existingEntity);
        return cloudConnectionMapper.toDto(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteCloudConnection(String id) {
        log.info("Deleting cloud connection with ID: {}", id);
        if (!cloudConnectionRepository.existsById(id)) {
            throw new NotFoundException("Cloud connection with ID '" + id + "' not found.");
        }
        cloudConnectionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CloudConnectionTestResultDTO testCloudConnection(String id) {
        log.info("Testing cloud connection with ID: {}", id);
        CloudConnectionEntity entity = cloudConnectionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cloud connection with ID '" + id + "' not found for testing."));

        // Placeholder for actual connection testing logic
        // This would involve: 
        // 1. Decrypting entity.getEncryptedCredentials() using encryptionService.decrypt()
        // 2. Using the decrypted credentials and entity.getConnectionParameters() 
        //    to attempt a connection to the specified cloudProviderType (e.g., using GCP/AWS SDKs).
        boolean testSuccess = false;
        String message = "Test not implemented for provider: " + entity.getProviderType();
        
        // Simulate a test
        try {
            String decryptedCreds = encryptionService.decrypt(entity.getEncryptedCredentials());
            if (decryptedCreds != null && !decryptedCreds.isEmpty()) {
                 // Simulate success if credentials exist for the sake of example
                message = "Simulated connection test successful for " + entity.getName();
                testSuccess = true; 
                log.info("Simulated connection test successful for ID: {}. Decrypted (sample): {}", id, decryptedCreds.substring(0, Math.min(decryptedCreds.length(), 10)));
            } else {
                message = "Simulated connection test failed: No credentials to test for " + entity.getName();
                log.warn("Simulated connection test failed for ID: {}. No credentials found.", id);
            }
        } catch (Exception e) {
            log.error("Error during simulated connection test for ID: {}", id, e);
            message = "Simulated connection test failed: " + e.getMessage();
        }

        entity.setLastConnectionTestAt(LocalDateTime.now());
        entity.setLastConnectionTestStatus(testSuccess ? "SUCCESS" : "FAILED");
        cloudConnectionRepository.save(entity);

        return CloudConnectionTestResultDTO.builder()
                .success(testSuccess)
                .message(message)
                .testedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public String getDecryptedCredentials(String id) {
        log.debug("Retrieving decrypted credentials for cloud connection ID: {} (internal use)", id);
        CloudConnectionEntity entity = cloudConnectionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Cloud connection with ID '" + id + "' not found."));
        
        if (!StringUtils.hasText(entity.getEncryptedCredentials())) {
            log.warn("No encrypted credentials found for cloud connection ID: {}", id);
            return null;
        }
        try {
            return encryptionService.decrypt(entity.getEncryptedCredentials());
        } catch (Exception e) {
            log.error("Failed to decrypt credentials for cloud connection ID: {}. Error: {}", id, e.getMessage());
            // Depending on policy, you might re-throw, or return null, or a specific error marker.
            // Throwing an exception is safer to indicate failure clearly.
            throw new RuntimeException("Failed to decrypt credentials for ID: " + id, e);
        }
    }
} 