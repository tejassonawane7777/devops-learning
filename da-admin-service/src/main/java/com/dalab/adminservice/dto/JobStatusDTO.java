package com.dalab.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobStatusDTO {
    private String jobId;
    private String serviceName; // Name of the service that owns the job
    private String jobType; // e.g., "DISCOVERY_SCAN", "AUTOLABEL_TASK", "ARCHIVAL_JOB"
    private String status; // e.g., "PENDING", "RUNNING", "COMPLETED_SUCCESS", "COMPLETED_FAILED", "UNKNOWN"
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Map<String, Object> details; // Any service-specific details about the job
    private String errorDetails; // Error message if the job failed
}