package com.dalab.adminservice.controller;

import com.dalab.adminservice.dto.AggregatedJobStatusDTO;
import com.dalab.adminservice.service.IJobStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/job-statuses")
@RequiredArgsConstructor
@Tag(name = "Job Status Management", description = "APIs for viewing aggregated job statuses across services.")
public class JobStatusController {

    private final IJobStatusService jobStatusService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VIEWER')") // Or more specific roles as needed
    @Operation(summary = "Get Aggregated Job Statuses",
               description = "Retrieves a list of all jobs from various microservices and their statuses.",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Successfully retrieved job statuses"),
                   @ApiResponse(responseCode = "500", description = "Internal server error while fetching statuses")
               })
    public ResponseEntity<AggregatedJobStatusDTO> getAggregatedJobStatuses() {
        AggregatedJobStatusDTO aggregatedStatus = jobStatusService.getAggregatedJobStatuses();
        return ResponseEntity.ok(aggregatedStatus);
    }
} 