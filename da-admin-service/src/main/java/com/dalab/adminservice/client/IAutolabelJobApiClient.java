package com.dalab.adminservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.dalab.adminservice.dto.JobStatusDTO;

/**
 * Feign client for Autolabel Job API
 */
@FeignClient(name = "da-autolabel", url = "${dalab.services.autolabel.url:http://localhost:8085}")
public interface IAutolabelJobApiClient {
    
    /**
     * Get all labeling jobs status
     * @return List of job status DTOs
     */
    @GetMapping("/api/v1/autolabel/labeling/jobs")
    List<JobStatusDTO> getAutolabelJobs();
} 