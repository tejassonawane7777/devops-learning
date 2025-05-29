package com.dalab.adminservice.service;

import com.dalab.adminservice.dto.CloudConnectionDTO;
import com.dalab.adminservice.dto.CloudConnectionTestResultDTO;

import java.util.List;
import java.util.Optional;

public interface ICloudConnectionService {
    List<CloudConnectionDTO> getAllCloudConnections();
    Optional<CloudConnectionDTO> getCloudConnectionById(String id);
    CloudConnectionDTO createCloudConnection(CloudConnectionDTO cloudConnectionDTO);
    CloudConnectionDTO updateCloudConnection(String id, CloudConnectionDTO cloudConnectionDTO);
    void deleteCloudConnection(String id);
    CloudConnectionTestResultDTO testCloudConnection(String id);
    // Method to get decrypted credentials - internal use, not exposed via API directly
    String getDecryptedCredentials(String id);
} 