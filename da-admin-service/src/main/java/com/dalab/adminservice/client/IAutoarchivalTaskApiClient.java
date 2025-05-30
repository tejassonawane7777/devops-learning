package com.dalab.adminservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.dalab.adminservice.dto.JobStatusDTO;

/**
 * Feign client for Autoarchival Task API
 */
@FeignClient(name = "da-autoarchival", url = "${dalab.services.autoarchival.url:http://localhost:8086}")
public interface IAutoarchivalTaskApiClient {
    
    /**
     * Get all archival tasks status
     * @return List of job status DTOs
     */
    @GetMapping("/api/v1/autoarchival/archival/tasks")
    List<JobStatusDTO> getArchivalTasks();
} 