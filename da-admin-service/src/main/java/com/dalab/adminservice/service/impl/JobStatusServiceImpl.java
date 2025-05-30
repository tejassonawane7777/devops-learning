package com.dalab.adminservice.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.dalab.adminservice.client.IAutoarchivalTaskApiClient;
import com.dalab.adminservice.client.IAutocomplianceJobApiClient;
import com.dalab.adminservice.client.IAutodeleteTaskApiClient;
import com.dalab.adminservice.client.IAutolabelJobApiClient;
import com.dalab.adminservice.client.IDiscoveryJobApiClient;
import com.dalab.adminservice.dto.AggregatedJobStatusDTO;
import com.dalab.adminservice.dto.JobStatusDTO;
import com.dalab.adminservice.service.IJobStatusService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for aggregating job statuses from all DALab microservices
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobStatusServiceImpl implements IJobStatusService {

    private final IDiscoveryJobApiClient discoveryJobApiClient;
    private final IAutolabelJobApiClient autolabelJobApiClient;
    private final IAutoarchivalTaskApiClient autoarchivalTaskApiClient;
    private final IAutodeleteTaskApiClient autodeleteTaskApiClient;
    private final IAutocomplianceJobApiClient autocomplianceJobApiClient;

    @Override
    public AggregatedJobStatusDTO getAggregatedJobStatuses() {
        log.debug("Aggregating job statuses from all DALab services");
        
        List<JobStatusDTO> allJobs = new ArrayList<>();
        
        // Aggregate jobs from all services with error handling
        aggregateFromService("Discovery", () -> discoveryJobApiClient.getDiscoveryJobs(), allJobs);
        aggregateFromService("Autolabel", () -> autolabelJobApiClient.getAutolabelJobs(), allJobs);
        aggregateFromService("Autoarchival", () -> autoarchivalTaskApiClient.getArchivalTasks(), allJobs);
        aggregateFromService("Autodelete", () -> autodeleteTaskApiClient.getDeletionTasks(), allJobs);
        aggregateFromService("Autocompliance", () -> autocomplianceJobApiClient.getComplianceReportJobs(), allJobs);
        
        return buildAggregatedResult(allJobs);
    }

    private void aggregateFromService(String serviceName, ServiceJobProvider provider, List<JobStatusDTO> allJobs) {
        try {
            List<JobStatusDTO> serviceJobs = provider.getJobs();
            if (serviceJobs != null) {
                allJobs.addAll(serviceJobs);
                log.debug("Aggregated {} jobs from {} service", serviceJobs.size(), serviceName);
            }
        } catch (Exception e) {
            log.warn("Failed to retrieve jobs from {} service: {}", serviceName, e.getMessage());
        }
    }

    private AggregatedJobStatusDTO buildAggregatedResult(List<JobStatusDTO> allJobs) {
        int totalJobs = allJobs.size();
        int pendingJobs = 0;
        int runningJobs = 0;
        int completedSuccessJobs = 0;
        int completedFailedJobs = 0;

        for (JobStatusDTO job : allJobs) {
            String status = job.getStatus();
            if (status == null) continue;
            
            switch (status.toUpperCase()) {
                case "PENDING":
                    pendingJobs++;
                    break;
                case "RUNNING":
                case "IN_PROGRESS":
                    runningJobs++;
                    break;
                case "COMPLETED_SUCCESS":
                case "COMPLETED":
                case "SUCCESS":
                    completedSuccessJobs++;
                    break;
                case "COMPLETED_FAILED":
                case "FAILED":
                case "ERROR":
                    completedFailedJobs++;
                    break;
            }
        }

        return AggregatedJobStatusDTO.builder()
                .totalJobs(totalJobs)
                .pendingJobs(pendingJobs)
                .runningJobs(runningJobs)
                .completedSuccessJobs(completedSuccessJobs)
                .completedFailedJobs(completedFailedJobs)
                .jobs(allJobs)
                .build();
    }

    @FunctionalInterface
    private interface ServiceJobProvider {
        List<JobStatusDTO> getJobs();
    }
} 