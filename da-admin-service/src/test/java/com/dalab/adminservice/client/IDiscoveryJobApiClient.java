package com.dalab.adminservice.client;

import com.dalab.adminservice.dto.JobStatusDTO;
import java.util.List;

/**
 * Test client interface for Discovery Job API
 */
public interface IDiscoveryJobApiClient {
    
    /**
     * Get all discovery jobs status
     * @return List of job status DTOs
     */
    List<JobStatusDTO> getDiscoveryJobs();
} 