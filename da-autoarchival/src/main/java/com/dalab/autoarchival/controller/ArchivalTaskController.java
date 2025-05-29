package com.dalab.autoarchival.controller;

import com.dalab.autoarchival.dto.ArchivalTaskListResponse;
import com.dalab.autoarchival.dto.ArchivalTaskRequest;
import com.dalab.autoarchival.dto.ArchivalTaskResponse;
import com.dalab.autoarchival.dto.ArchivalTaskStatusDTO;
import com.dalab.autoarchival.dto.TaskApprovalRequest;
import com.dalab.autoarchival.dto.RestoreRequestDTO;
import com.dalab.autoarchival.dto.RestoreResponseDTO;
import com.dalab.autoarchival.service.IArchivalTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/archival/tasks")
@RequiredArgsConstructor
@Slf4j
public class ArchivalTaskController {

    private final IArchivalTaskService archivalTaskService;

    /**
     * Submits a new archival task for specified assets.
     * Requires DATA_STEWARD or ADMIN role.
     *
     * @param taskRequest The archival task request details.
     * @return ResponseEntity with ArchivalTaskResponse indicating task submission status.
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD')")
    public ResponseEntity<ArchivalTaskResponse> submitArchivalTask(@Valid @RequestBody ArchivalTaskRequest taskRequest) {
        log.info("Received request to submit archival task: {}", taskRequest.getTaskName());
        try {
            ArchivalTaskResponse response = archivalTaskService.submitArchivalTask(taskRequest);
            if ("FAILED_VALIDATION".equals(response.getStatus())) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Unexpected error submitting archival task '{}': {}", taskRequest.getTaskName(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ArchivalTaskResponse.builder()
                            .taskName(taskRequest.getTaskName())
                            .status("ERROR")
                            .message("An unexpected error occurred while submitting the archival task.")
                            .submittedAt(java.time.LocalDateTime.now())
                            .build());
        }
    }

    /**
     * Retrieves the status of a specific archival task.
     * Requires DATA_STEWARD, ADMIN, or USER role (user who submitted, or involved).
     *
     * @param taskId The ID of the archival task.
     * @return ResponseEntity with ArchivalTaskStatusDTO or Not Found.
     */
    @GetMapping("/{taskId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_USER')") // User role may need further refinement (e.g., task owner)
    public ResponseEntity<ArchivalTaskStatusDTO> getArchivalTaskStatus(@PathVariable String taskId) {
        log.info("Request to retrieve status for archival task ID: {}", taskId);
        ArchivalTaskStatusDTO statusDTO = archivalTaskService.getTaskStatus(taskId);
        if (statusDTO != null) {
            return ResponseEntity.ok(statusDTO);
        } else {
            log.warn("Archival task with ID '{}' not found.", taskId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Lists all archival tasks with pagination.
     * Requires DATA_STEWARD, ADMIN, or USER role.
     *
     * @param pageable Pagination information.
     * @return ResponseEntity with ArchivalTaskListResponse.
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_USER')")
    public ResponseEntity<ArchivalTaskListResponse> listArchivalTasks(@PageableDefault(size = 20) Pageable pageable) {
        log.info("Request to list archival tasks. Pagination: {}", pageable);
        try {
            ArchivalTaskListResponse response = archivalTaskService.listTasks(pageable);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error listing archival tasks: {}", e.getMessage(), e);
            // Consider a more specific error response DTO if needed
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Approves a pending archival task.
     * Requires ADMIN or designated approver role.
     */
    @PostMapping("/{taskId}/approve")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Or a more specific approver role
    public ResponseEntity<ArchivalTaskStatusDTO> approveArchivalTask(@PathVariable String taskId, 
                                                                   @RequestBody(required = false) TaskApprovalRequest approvalRequest) {
        log.info("Request to approve archival task ID: {}. Comments: {}", taskId, approvalRequest != null ? approvalRequest.getComments() : "N/A");
        ArchivalTaskStatusDTO updatedStatus = archivalTaskService.approveTask(taskId, approvalRequest);
        if (updatedStatus == null) {
            return ResponseEntity.notFound().build();
        }
        if ("APPROVED".equals(updatedStatus.getStatus()) || "SUBMITTED".equals(updatedStatus.getStatus())) { // Or other success states
            return ResponseEntity.ok(updatedStatus);
        } else {
            // Task might not have been in an approvable state
            return ResponseEntity.status(HttpStatus.CONFLICT).body(updatedStatus);
        }
    }

    /**
     * Rejects a pending archival task.
     * Requires ADMIN or designated approver role.
     */
    @PostMapping("/{taskId}/reject")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Or a more specific approver role
    public ResponseEntity<ArchivalTaskStatusDTO> rejectArchivalTask(@PathVariable String taskId, 
                                                                  @RequestBody(required = false) TaskApprovalRequest rejectionRequest) {
        log.info("Request to reject archival task ID: {}. Comments: {}", taskId, rejectionRequest != null ? rejectionRequest.getComments() : "N/A");
        ArchivalTaskStatusDTO updatedStatus = archivalTaskService.rejectTask(taskId, rejectionRequest);
        if (updatedStatus == null) {
            return ResponseEntity.notFound().build();
        }
        if ("REJECTED".equals(updatedStatus.getStatus())) {
            return ResponseEntity.ok(updatedStatus);
        } else {
            // Task might not have been in a rejectable state
            return ResponseEntity.status(HttpStatus.CONFLICT).body(updatedStatus);
        }
package com.dalab.autoarchival.controller;

import com.dalab.autoarchival.dto.ArchivalTaskListResponse;
import com.dalab.autoarchival.dto.ArchivalTaskRequest;
import com.dalab.autoarchival.dto.ArchivalTaskResponse;
import com.dalab.autoarchival.dto.ArchivalTaskStatusDTO;
import com.dalab.autoarchival.dto.TaskApprovalRequest;
import com.dalab.autoarchival.service.IArchivalTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/archival/tasks")
@RequiredArgsConstructor
@Slf4j
public class ArchivalTaskController {

    private final IArchivalTaskService archivalTaskService;

    /**
     * Submits a new archival task for specified assets.
     * Requires DATA_STEWARD or ADMIN role.
     *
     * @param taskRequest The archival task request details.
     * @return ResponseEntity with ArchivalTaskResponse indicating task submission status.
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD')")
    public ResponseEntity<ArchivalTaskResponse> submitArchivalTask(@Valid @RequestBody ArchivalTaskRequest taskRequest) {
        log.info("Received request to submit archival task: {}", taskRequest.getTaskName());
        try {
            ArchivalTaskResponse response = archivalTaskService.submitArchivalTask(taskRequest);
            if ("FAILED_VALIDATION".equals(response.getStatus())) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Unexpected error submitting archival task '{}': {}", taskRequest.getTaskName(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ArchivalTaskResponse.builder()
                            .taskName(taskRequest.getTaskName())
                            .status("ERROR")
                            .message("An unexpected error occurred while submitting the archival task.")
                            .submittedAt(java.time.LocalDateTime.now())
                            .build());
        }
    }

    /**
     * Retrieves the status of a specific archival task.
     * Requires DATA_STEWARD, ADMIN, or USER role (user who submitted, or involved).
     *
     * @param taskId The ID of the archival task.
     * @return ResponseEntity with ArchivalTaskStatusDTO or Not Found.
     */
    @GetMapping("/{taskId}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_USER')") // User role may need further refinement (e.g., task owner)
    public ResponseEntity<ArchivalTaskStatusDTO> getArchivalTaskStatus(@PathVariable String taskId) {
        log.info("Request to retrieve status for archival task ID: {}", taskId);
        ArchivalTaskStatusDTO statusDTO = archivalTaskService.getTaskStatus(taskId);
        if (statusDTO != null) {
            return ResponseEntity.ok(statusDTO);
        } else {
            log.warn("Archival task with ID '{}' not found.", taskId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Lists all archival tasks with pagination.
     * Requires DATA_STEWARD, ADMIN, or USER role.
     *
     * @param pageable Pagination information.
     * @return ResponseEntity with ArchivalTaskListResponse.
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_DATA_STEWARD', 'ROLE_USER')")
    public ResponseEntity<ArchivalTaskListResponse> listArchivalTasks(@PageableDefault(size = 20) Pageable pageable) {
        log.info("Request to list archival tasks. Pagination: {}", pageable);
        try {
            ArchivalTaskListResponse response = archivalTaskService.listTasks(pageable);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error listing archival tasks: {}", e.getMessage(), e);
            // Consider a more specific error response DTO if needed
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Approves a pending archival task.
     * Requires ADMIN or designated approver role.
     */
    @PostMapping("/{taskId}/approve")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Or a more specific approver role
    public ResponseEntity<ArchivalTaskStatusDTO> approveArchivalTask(@PathVariable String taskId, 
                                                                   @RequestBody(required = false) TaskApprovalRequest approvalRequest) {
        log.info("Request to approve archival task ID: {}. Comments: {}", taskId, approvalRequest != null ? approvalRequest.getComments() : "N/A");
        ArchivalTaskStatusDTO updatedStatus = archivalTaskService.approveTask(taskId, approvalRequest);
        if (updatedStatus == null) {
            return ResponseEntity.notFound().build();
        }
        if ("APPROVED".equals(updatedStatus.getStatus()) || "SUBMITTED".equals(updatedStatus.getStatus())) { // Or other success states
            return ResponseEntity.ok(updatedStatus);
        } else {
            // Task might not have been in an approvable state
            return ResponseEntity.status(HttpStatus.CONFLICT).body(updatedStatus);
        }
    }

    /**
     * Rejects a pending archival task.
     * Requires ADMIN or designated approver role.
     */
    @PostMapping("/{taskId}/reject")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // Or a more specific approver role
    public ResponseEntity<ArchivalTaskStatusDTO> rejectArchivalTask(@PathVariable String taskId, 
                                                                  @RequestBody(required = false) TaskApprovalRequest rejectionRequest) {
        log.info("Request to reject archival task ID: {}. Comments: {}", taskId, rejectionRequest != null ? rejectionRequest.getComments() : "N/A");
        ArchivalTaskStatusDTO updatedStatus = archivalTaskService.rejectTask(taskId, rejectionRequest);
        if (updatedStatus == null) {
            return ResponseEntity.notFound().build();
        }
        if ("REJECTED".equals(updatedStatus.getStatus())) {
            return ResponseEntity.ok(updatedStatus);
        } else {
            // Task might not have been in a rejectable state
            return ResponseEntity.status(HttpStatus.CONFLICT).body(updatedStatus);
        }
    }

    // POST /tasks/{taskId}/restore to be added later
} 