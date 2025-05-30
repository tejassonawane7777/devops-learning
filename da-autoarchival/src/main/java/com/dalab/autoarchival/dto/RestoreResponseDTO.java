package com.dalab.autoarchival.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for restore operation response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestoreResponseDTO {
    
    private String restoreTaskId;
    private String archivalTaskId;
    private String status; // SUBMITTED, IN_PROGRESS, COMPLETED, FAILED
    private String message;
    private List<String> assetIds;
    private LocalDateTime requestedAt;
    private LocalDateTime estimatedCompletionAt;
    private String targetLocation;
    private Integer retentionDays;
    
} 