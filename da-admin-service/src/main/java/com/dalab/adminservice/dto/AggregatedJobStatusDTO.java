package com.dalab.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedJobStatusDTO {
    private List<JobStatusDTO> jobs;
    private int totalJobs;
    private int pendingJobs;
    private int runningJobs;
    private int completedSuccessJobs;
    private int completedFailedJobs;
    // Add any other summary fields as needed
} 