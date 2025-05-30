package com.dalab.adminservice.client;

import java.util.List;

import com.dalab.adminservice.dto.JobStatusDTO;

/**
 * Test client interface for Autodelete Task API
 */
public interface IAutodeleteTaskApiClient {
    
    /**
     * Get all deletion tasks status
     * @return List of job status DTOs
     */
    List<JobStatusDTO> getDeletionTasks();
} 