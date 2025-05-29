package com.dalab.adminservice.client;

import com.dalab.adminservice.dto.JobStatusDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "autocompliance-service", url = "${feign.client.config.autocompliance-service.url:/api/v1/compliance}") // Placeholder URL
public interface IAutocomplianceJobApiClient {

    // Assuming an endpoint like /api/v1/compliance/reports/jobs exists or will be created
    @GetMapping("/reports/jobs")
    List<JobStatusDTO> getComplianceReportJobs();

    @GetMapping("/reports/jobs/{jobId}")
    JobStatusDTO getComplianceReportJobById(@PathVariable("jobId") String jobId);
} 