package com.dalab.autoarchival.service;

import com.dalab.autoarchival.dto.ArchivalTaskListResponse;
import com.dalab.autoarchival.dto.ArchivalTaskRequest;
import com.dalab.autoarchival.dto.ArchivalTaskResponse;
import com.dalab.autoarchival.dto.ArchivalTaskStatusDTO;
import com.dalab.autoarchival.dto.TaskApprovalRequest;
import com.dalab.autoarchival.dto.RestoreRequestDTO;
import com.dalab.autoarchival.dto.RestoreResponseDTO;
// Potentially add other DTOs like ArchivalTaskSummaryDTO if needed for other methods
import org.springframework.data.domain.Pageable;

public interface IArchivalTaskService {

    /**
     * Submits a new archival task.
     *
     * @param request The archival task request.
     * @return ArchivalTaskResponse indicating the outcome of the submission.
     */
    ArchivalTaskResponse submitArchivalTask(ArchivalTaskRequest request);

    /**
     * Retrieves the status of a specific archival task.
     *
     * @param taskId The ID of the task.
     * @return ArchivalTaskStatusDTO containing the detailed status, or null if not found.
     */
    ArchivalTaskStatusDTO getTaskStatus(String taskId);

    /**
     * Lists all archival tasks with pagination.
     *
     * @param pageable Pagination information.
     * @return ArchivalTaskListResponse containing the paginated list of tasks.
     */
    ArchivalTaskListResponse listTasks(Pageable pageable);

    /**
     * Approves a task.
     *
     * @param taskId The ID of the task to be approved.
     * @param approvalRequest DTO containing approval parameters.
     * @return ArchivalTaskStatusDTO indicating the outcome of the approval.
     */
    ArchivalTaskStatusDTO approveTask(String taskId, TaskApprovalRequest approvalRequest);

    /**
     * Rejects a task.
     *
     * @param taskId The ID of the task to be rejected.
     * @param rejectionRequest DTO containing rejection parameters.
     * @return ArchivalTaskStatusDTO indicating the outcome of the rejection.
     */
    ArchivalTaskStatusDTO rejectTask(String taskId, TaskApprovalRequest rejectionRequest);

    /**
     * Requests restoration of assets associated with an archival task.
     *
     * @param taskId The ID of the original archival task whose assets are to be restored.
     * @param restoreRequest DTO containing restore parameters.
     * @return RestoreResponseDTO indicating the outcome of the restore request.
     */
    RestoreResponseDTO requestRestore(String taskId, RestoreRequestDTO restoreRequest);

    /**
     * Processes archival action from policy engine events.
     *
     * @param event The policy action event containing archival instructions.
     */
    void processArchivalAction(java.util.Map<String, Object> event);

    // Future methods:
    // Page<ArchivalTaskSummaryDTO> listTasks(Pageable pageable);
    // void approveTask(String taskId, String approverComments);
    // void rejectTask(String taskId, String rejectorComments);
    // ArchivalTaskResponse requestRestore(String taskId, RestoreRequestDTO restoreRequest);
} 