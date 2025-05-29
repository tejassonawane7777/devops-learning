package com.dalab.adminservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Result of a cloud connection test operation.")
public class CloudConnectionTestResultDTO {

    @Schema(description = "Indicates whether the connection test was successful.", example = "true")
    private boolean success;

    @Schema(description = "A message detailing the test result, including error information if applicable.", example = "Connection to GCP project 'my-gcp-project' successful.")
    private String message;

    @Schema(description = "Timestamp of when the test was performed.")
    private String testedAt; // Can be LocalDateTime
} 