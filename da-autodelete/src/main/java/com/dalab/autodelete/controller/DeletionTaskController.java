package com.dalab.autodelete.controller;

import com.dalab.autodelete.dto.*;
import com.dalab.autodelete.service.IDeletionTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/deletion/tasks")
@Tag(name = "Deletion Task API", description = "APIs for managing auto-deletion tasks")
@RequiredArgsConstructor
public class DeletionTaskController {

    private final IDeletionTaskService deletionTaskService;

    @Operation(summary = "Submit a new deletion task",
               responses = {
                   @ApiResponse(responseCode = "202", description = "Task accepted for processing or approval"),
                   @ApiResponse(responseCode = "400", description = "Invalid request payload or validation error")
               })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD', 'AUTOMATION_SERVICE')") // AUTOMATION_SERVICE for system-triggered tasks
    public ResponseEntity<DeletionTaskResponse> submitDeletionTask(@Valid @RequestBody DeletionTaskRequest request) {
        DeletionTaskResponse response = deletionTaskService.submitDeletionTask(request);
        if ("FAILED_VALIDATION".equals(response.getStatus())) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @Operation(summary = "Get deletion task status by ID",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Successfully retrieved task status"),
                   @ApiResponse(responseCode = "404", description = "Task not found")
               })
    @GetMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD', 'USER', 'AUTOMATION_SERVICE')") // USER can see their own tasks, need filtering logic in service
    public ResponseEntity<DeletionTaskStatusDTO> getDeletionTaskStatus(@Parameter(description = "ID of the deletion task") @PathVariable String taskId) {
        DeletionTaskStatusDTO status = deletionTaskService.getTaskStatus(taskId);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        // TODO: Add logic to check if the authenticated user is allowed to see this task (e.g., if they triggered it)
        return ResponseEntity.ok(status);
    }

    @Operation(summary = "List all deletion tasks",
               description = "Lists deletion tasks with pagination. ADMINs/DATA_STEWARDS see all, others might see a filtered list.")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD', 'USER', 'AUTOMATION_SERVICE')")
    public ResponseEntity<DeletionTaskListResponse> listDeletionTasks(@PageableDefault(size = 20) Pageable pageable) {
        // TODO: Service layer should handle filtering based on user role (e.g., non-admins see only their tasks)
        DeletionTaskListResponse response = deletionTaskService.listTasks(pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Approve a pending deletion task",
               description = "Only users with ADMIN or DATA_STEWARD role can approve tasks.",
               responses = {
                   @ApiResponse(responseCode = "200", description = "Task approved successfully"),
                   @ApiResponse(responseCode = "404", description = "Task not found"),
                   @ApiResponse(responseCode = "409", description = "Task is not in a state that can be approved")
               })
    @PostMapping("/{taskId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD')")
    public ResponseEntity<DeletionTaskStatusDTO> approveDeletionTask(
            @Parameter(description = "ID of the task to approve") @PathVariable String taskId,
            @RequestBody(required = false) TaskApprovalRequest approvalRequest) {
        DeletionTaskStatusDTO status = deletionTaskService.approveTask(taskId, approvalRequest);
        if (status == null) { // Should be handled by an exception in a real service normally
            return ResponseEntity.notFound().build();
        }
        if (status.getErrorMessages() != null && !status.getErrorMessages().isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(status);
        }
        return ResponseEntity.ok(status);
    }

    @Operation(summary = "Reject a pending deletion task",
            description = "Only users with ADMIN or DATA_STEWARD role can reject tasks.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task rejected successfully"),
                    @ApiResponse(responseCode = "404", description = "Task not found"),
                    @ApiResponse(responseCode = "409", description = "Task is not in a state that can be rejected")
            })
    @PostMapping("/{taskId}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_STEWARD')")
    public ResponseEntity<DeletionTaskStatusDTO> rejectDeletionTask(
            @Parameter(description = "ID of the task to reject") @PathVariable String taskId,
            @RequestBody(required = false) TaskApprovalRequest rejectionRequest) {
        DeletionTaskStatusDTO status = deletionTaskService.rejectTask(taskId, rejectionRequest);
        if (status == null) { // Should be handled by an exception
            return ResponseEntity.notFound().build();
        }
        if (status.getErrorMessages() != null && !status.getErrorMessages().isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(status);
        }
        return ResponseEntity.ok(status);
    }
} 