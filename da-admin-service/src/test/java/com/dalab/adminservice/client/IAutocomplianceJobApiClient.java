package com.dalab.adminservice.client;

import java.util.List;

import com.dalab.adminservice.dto.JobStatusDTO;

/**
 * Test client interface for Autocompliance Job API
 */
public interface IAutocomplianceJobApiClient {
    
    /**
     * Get all compliance report jobs status
     * @return List of job status DTOs
     */
    List<JobStatusDTO> getComplianceReportJobs();
} 