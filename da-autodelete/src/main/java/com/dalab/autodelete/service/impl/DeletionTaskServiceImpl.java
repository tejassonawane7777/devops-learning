package com.dalab.autodelete.service.impl;

import com.dalab.autodelete.dto.*;
import com.dalab.autodelete.mapper.DeletionTaskMapper;
import com.dalab.autodelete.model.DeletionStatus;
import com.dalab.autodelete.model.DeletionTaskEntity;
import com.dalab.autodelete.repository.DeletionTaskRepository;
import com.dalab.autodelete.service.IDeletionConfigService;
import com.dalab.autodelete.service.IDeletionTaskService;
import com.dalab.autodelete.service.exception.DeletionTaskNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("deletionTaskService") // Explicit bean name
@RequiredArgsConstructor
@Slf4j
public class DeletionTaskServiceImpl implements IDeletionTaskService {

    private final DeletionTaskRepository taskRepository;
    private final DeletionTaskMapper taskMapper;
    private final IDeletionConfigService deletionConfigService; // JPA version

    @Override
    @Transactional
    public DeletionTaskResponse submitDeletionTask(DeletionTaskRequest request) {
        log.info("Submitting new deletion task: Name='{}', TriggeredBy='{}'", request.getTaskName(), request.getTriggeredBy());

        if (request.getScope() == null || request.getScope().getAssetIds() == null || request.getScope().getAssetIds().isEmpty()) {
            log.warn("Deletion task submission failed for task '{}': Asset IDs are missing.", request.getTaskName());
            return DeletionTaskResponse.builder()
                    .taskId(null)
                    .taskName(request.getTaskName())
                    .status(DeletionStatus.FAILED.name()) // Using enum name for status consistency
                    .submittedAt(LocalDateTime.now())
                    .message("Deletion scope must contain at least one asset ID.")
                    .build();
        }

        DeletionTaskEntity entity = taskMapper.requestToEntity(request);
        entity.setTaskId(UUID.randomUUID().toString());
        entity.setSubmittedAt(LocalDateTime.now());

        DeletionConfigDTO globalConfig = deletionConfigService.getDeletionConfig();
        boolean isSoftDelete = determineIfSoftDelete(request, globalConfig);
        boolean requiresApproval = determineApprovalRequirement(request, globalConfig, isSoftDelete);

        entity.setStatus(requiresApproval ? DeletionStatus.PENDING_APPROVAL : DeletionStatus.SUBMITTED);
        
        // Initialize asset statuses if scope is present
        if (request.getScope() != null && request.getScope().getAssetIds() != null) {
            List<DeletionTaskEntity.AssetDeletionStatusData> initialAssetStatuses = request.getScope().getAssetIds().stream()
                .map(assetId -> new DeletionTaskEntity.AssetDeletionStatusData(assetId, null, "PENDING", isSoftDelete ? "SOFT" : "HARD", null, null))
                .collect(Collectors.toList());
            entity.setAssetStatuses(initialAssetStatuses);
            entity.setTotalAssetsInScope(initialAssetStatuses.size());
            entity.setAssetsPendingProcessing(initialAssetStatuses.size());
            entity.setAssetsFailedToProcess(0);
            entity.setAssetsProcessedSuccessfully(0);
        }

        DeletionTaskEntity savedEntity = taskRepository.save(entity);
        log.info("Deletion task '{}' submitted with ID {} and status {}.", savedEntity.getTaskName(), savedEntity.getTaskId(), savedEntity.getStatus());
        return taskMapper.entityToTaskResponse(savedEntity);
    }

    private boolean determineIfSoftDelete(DeletionTaskRequest request, DeletionConfigDTO globalConfig) {
        if (request.getOverrideConfig() != null && request.getOverrideConfig().getSoftDelete() != null) {
            return request.getOverrideConfig().getSoftDelete();
        }
        return globalConfig.isSoftDeleteByDefault();
    }

    private boolean determineApprovalRequirement(DeletionTaskRequest request, DeletionConfigDTO globalConfig, boolean isSoftDelete) {
        if (request.getOverrideConfig() != null && request.getOverrideConfig().getRequireApproval() != null) {
            return request.getOverrideConfig().getRequireApproval();
        }
        return isSoftDelete ? globalConfig.isRequireApprovalForSoftDelete() : globalConfig.isRequireApprovalForHardDelete();
    }

    @Override
    @Transactional(readOnly = true)
    public DeletionTaskStatusDTO getTaskStatus(String taskId) {
        log.debug("Fetching status for deletion task ID: {}", taskId);
        return taskRepository.findById(taskId)
                .map(taskMapper::entityToStatusDTO)
                .orElse(null); // Controller handles null by returning 404
    }

    @Override
    @Transactional(readOnly = true)
    public DeletionTaskListResponse listTasks(Pageable pageable) {
        log.debug("Listing deletion tasks with pagination: {}", pageable);
        Page<DeletionTaskEntity> taskPage = taskRepository.findAll(pageable);
        List<DeletionTaskStatusDTO> dtoList = taskPage.getContent().stream()
                .map(taskMapper::entityToStatusDTO)
                .collect(Collectors.toList());
        PageImpl<DeletionTaskStatusDTO> dtoPage = new PageImpl<>(dtoList, pageable, taskPage.getTotalElements());
        return DeletionTaskListResponse.fromPage(dtoPage);
    }

    @Override
    @Transactional
    public DeletionTaskStatusDTO approveTask(String taskId, TaskApprovalRequest approvalRequest) {
        log.info("Approving deletion task ID: {}", taskId);
        DeletionTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new DeletionTaskNotFoundException(taskId, "approve"));

        if (task.getStatus() != DeletionStatus.PENDING_APPROVAL) {
            log.warn("Cannot approve task {}: not in PENDING_APPROVAL state (current: {}).", taskId, task.getStatus());
            DeletionTaskStatusDTO currentStatusDto = taskMapper.entityToStatusDTO(task);
            currentStatusDto.setErrorMessages(Collections.singletonList("Task is not in a state that can be approved."));
            return currentStatusDto;
        }
        task.setStatus(DeletionStatus.APPROVED); // Or SUBMITTED if it bypasses a queue and goes to processing
        if (approvalRequest != null) {
            task.setApprovalComments(approvalRequest.getComments());
        }
        // TODO: Trigger async processing of the task if approval is the gate
        DeletionTaskEntity savedTask = taskRepository.save(task);
        log.info("Deletion task {} approved, new status: {}.", taskId, savedTask.getStatus());
        return taskMapper.entityToStatusDTO(savedTask);
    }

    @Override
    @Transactional
    public DeletionTaskStatusDTO rejectTask(String taskId, TaskApprovalRequest rejectionRequest) {
        log.info("Rejecting deletion task ID: {}", taskId);
        DeletionTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new DeletionTaskNotFoundException(taskId, "reject"));

        if (task.getStatus() != DeletionStatus.PENDING_APPROVAL) {
            log.warn("Cannot reject task {}: not in PENDING_APPROVAL state (current: {}).", taskId, task.getStatus());
            DeletionTaskStatusDTO currentStatusDto = taskMapper.entityToStatusDTO(task);
            currentStatusDto.setErrorMessages(Collections.singletonList("Task is not in a state that can be rejected."));
            return currentStatusDto;
        }
        task.setStatus(DeletionStatus.REJECTED);
        if (rejectionRequest != null) {
            task.setRejectionComments(rejectionRequest.getComments());
        }
        DeletionTaskEntity savedTask = taskRepository.save(task);
        log.info("Deletion task {} rejected, new status: {}.", taskId, savedTask.getStatus());
        return taskMapper.entityToStatusDTO(savedTask);
    }
} 