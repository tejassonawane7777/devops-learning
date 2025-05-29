package com.dalab.reporting.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReportDefinitionDTO {
    private UUID id;

    @NotBlank(message = "Report key cannot be blank")
    @Size(max = 100, message = "Report key must be less than 100 characters")
    private String reportKey;

    @NotBlank(message = "Display name cannot be blank")
    @Size(max = 255, message = "Display name must be less than 255 characters")
    private String displayName;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;

    private Map<String, Object> defaultParameters;

    @Size(max = 100, message = "Default schedule cron must be less than 100 characters")
    private String defaultScheduleCron;

    private boolean enabled;
    private Instant createdAt;
    private Instant updatedAt;
} 