package com.dalab.adminservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.dalab.adminservice.dto.JobStatusDTO;

/**
 * Feign client for Autodelete Task API
 */
@FeignClient(name = "da-autodelete", url = "${dalab.services.autodelete.url:http://localhost:8087}")
public interface IAutodeleteTaskApiClient {
    
    /**
     * Get all deletion tasks status
     * @return List of job status DTOs
     */
    @GetMapping("/api/v1/autodelete/deletion/tasks")
    List<JobStatusDTO> getDeletionTasks();
} 