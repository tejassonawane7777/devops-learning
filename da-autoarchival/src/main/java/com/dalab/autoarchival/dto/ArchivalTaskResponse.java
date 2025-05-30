package com.dalab.autoarchival.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for archival task submission response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivalTaskResponse {
    
    private String taskId;
    private String taskName;
    private String status;
    private String message;
    private LocalDateTime submittedAt;
    private String submittedBy;
    private Integer estimatedProcessingTimeMinutes;
    
} 