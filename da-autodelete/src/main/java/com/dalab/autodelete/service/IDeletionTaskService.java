package com.dalab.autodelete.service;

import com.dalab.autodelete.dto.DeletionTaskRequest;
import com.dalab.autodelete.dto.DeletionTaskResponse;
import com.dalab.autodelete.dto.DeletionTaskStatusDTO;
import com.dalab.autodelete.dto.DeletionTaskListResponse;
import com.dalab.autodelete.dto.TaskApprovalRequest;
import org.springframework.data.domain.Pageable;

public interface IDeletionTaskService {

    /**
     * Submits a new task for asset deletion.
     * @param request The deletion task request details.
     * @return A response containing the task ID and initial status.
     */
    DeletionTaskResponse submitDeletionTask(DeletionTaskRequest request);

    /**
     * Retrieves the status of a specific deletion task.
     * @param taskId The ID of the task.
     * @return The status DTO of the task, or null if not found.
     */
    DeletionTaskStatusDTO getTaskStatus(String taskId);

    /**
     * Lists all deletion tasks with pagination.
     * @param pageable Pagination information.
     * @return A paginated list of task statuses.
     */
    DeletionTaskListResponse listTasks(Pageable pageable);

    /**
     * Approves a pending deletion task.
     * @param taskId The ID of the task to approve.
     * @param approvalRequest Details for the approval (e.g., comments).
     * @return The updated status DTO of the task.
     */
    DeletionTaskStatusDTO approveTask(String taskId, TaskApprovalRequest approvalRequest);

    /**
     * Rejects a pending deletion task.
     * @param taskId The ID of the task to reject.
     * @param rejectionRequest Details for the rejection (e.g., comments).
     * @return The updated status DTO of the task.
     */
    DeletionTaskStatusDTO rejectTask(String taskId, TaskApprovalRequest rejectionRequest);
} 