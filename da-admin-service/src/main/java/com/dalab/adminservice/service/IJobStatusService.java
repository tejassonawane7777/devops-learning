package com.dalab.adminservice.service;

import com.dalab.adminservice.dto.AggregatedJobStatusDTO;

/**
 * Service interface for job status aggregation operations.
 */
public interface IJobStatusService {
    
    /**
     * Get aggregated job statuses from all microservices.
     * @return Aggregated job status DTO
     */
    AggregatedJobStatusDTO getAggregatedJobStatuses();
    
} 