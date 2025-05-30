package com.dalab.autoarchival.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for restore request from archived storage.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestoreRequestDTO {
    
    @NotNull
    @NotEmpty
    private List<String> assetIds;
    
    private String requestedBy;
    private String reason;
    private String targetLocation;
    private Integer retentionDays; // How long to keep restored data accessible
    private Boolean priorityRestore; // Fast restore vs standard
    private String restoreTier; // Added field expected by service
    
} 