package com.dalab.adminservice.client;

import com.dalab.adminservice.dto.JobStatusDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// The name "discovery-service" should match a Feign client configuration in application.properties
// e.g., feign.client.config.discovery-service.url=http://da-discovery-service-host:port/api/v1/discovery
// The path here is relative to the URL configured for the Feign client.
@FeignClient(name = "discovery-service", url = "${feign.client.config.discovery-service.url:/api/v1/discovery}") // Placeholder URL
public interface IDiscoveryJobApiClient {

    // Assuming da-discovery exposes an endpoint like /api/v1/discovery/jobs that returns a list of its jobs
    // and that its Job DTO is compatible or can be mapped to our common JobStatusDTO
    @GetMapping("/jobs") // This path is relative to the Feign client's configured URL
    List<JobStatusDTO> getDiscoveryJobs();

    @GetMapping("/jobs/{jobId}")
    JobStatusDTO getDiscoveryJobById(@PathVariable("jobId") String jobId);
} 