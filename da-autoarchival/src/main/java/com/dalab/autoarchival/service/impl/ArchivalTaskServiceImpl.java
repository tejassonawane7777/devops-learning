package com.dalab.autoarchival.service.impl;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dalab.autoarchival.dto.ArchivalConfigDTO;
import com.dalab.autoarchival.dto.ArchivalTaskListResponse;
import com.dalab.autoarchival.dto.ArchivalTaskRequest;
import com.dalab.autoarchival.dto.ArchivalTaskResponse;
import com.dalab.autoarchival.dto.ArchivalTaskStatusDTO;
import com.dalab.autoarchival.dto.RestoreRequestDTO;
import com.dalab.autoarchival.dto.RestoreResponseDTO;
import com.dalab.autoarchival.dto.TaskApprovalRequest;
import com.dalab.autoarchival.mapper.ArchivalTaskMapper;
import com.dalab.autoarchival.model.ArchivalStatus;
import com.dalab.autoarchival.model.ArchivalTaskEntity;
import com.dalab.autoarchival.repository.ArchivalTaskRepository;
import com.dalab.autoarchival.service.IArchivalConfigService;
import com.dalab.autoarchival.service.IArchivalTaskService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service("archivalTaskService") // Specify bean name
@RequiredArgsConstructor
@Slf4j
public class ArchivalTaskServiceImpl implements IArchivalTaskService {

    private final ArchivalTaskRepository taskRepository;
    private final ArchivalTaskMapper taskMapper;
    private final IArchivalConfigService archivalConfigService; // JPA version

    @Override
    @Transactional
    public ArchivalTaskResponse submitArchivalTask(ArchivalTaskRequest request) {
        log.info("Submitting new archival task: {}", request.getTaskName());
        if (request.getScope() == null || request.getScope().getAssetIds() == null || request.getScope().getAssetIds().isEmpty()) {
            log.warn("Archival task submission failed for task {}: Asset IDs are missing.", request.getTaskName());
            // Not creating an entity for a failed validation that doesn't hit DB
            return ArchivalTaskResponse.builder()
                    .taskId(null) // No ID generated
                    .taskName(request.getTaskName())
                    .status("FAILED_VALIDATION")
                    .submittedAt(LocalDateTime.now())
                    .message("Archival scope must contain at least one asset ID.")
                    .build();
        }

        ArchivalTaskEntity entity = taskMapper.requestToEntity(request);
        entity.setTaskId(UUID.randomUUID().toString());
        entity.setSubmittedAt(LocalDateTime.now());

        ArchivalConfigDTO globalConfig = archivalConfigService.getArchivalConfig();
        if (globalConfig.isRequireApprovalForArchival()) {
            entity.setStatus(ArchivalStatus.PENDING_APPROVAL);
        } else {
            entity.setStatus(ArchivalStatus.SUBMITTED);
            // TODO: If not pending approval, potentially trigger async processing immediately
        }
        
        // Initialize asset statuses if scope is present
        if (request.getScope() != null && request.getScope().getAssetIds() != null) {
            List<ArchivalTaskEntity.AssetArchivalStatusData> initialAssetStatuses = request.getScope().getAssetIds().stream()
                .map(assetId -> new ArchivalTaskEntity.AssetArchivalStatusData(assetId, null, "PENDING", null, null, null, null))
                .collect(Collectors.toList());
            entity.setAssetStatuses(initialAssetStatuses);
            entity.setAssetsPendingArchival(initialAssetStatuses.size());
        }

        ArchivalTaskEntity savedEntity = taskRepository.save(entity);
        log.info("Archival task {} submitted with ID {} and status {}.", savedEntity.getTaskName(), savedEntity.getTaskId(), savedEntity.getStatus());
        return taskMapper.entityToTaskResponse(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivalTaskStatusDTO getTaskStatus(String taskId) {
        log.debug("Fetching status for archival task ID: {}", taskId);
        return taskRepository.findById(taskId)
                .map(taskMapper::entityToStatusDTO)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public ArchivalTaskListResponse listTasks(Pageable pageable) {
        log.debug("Listing archival tasks with pagination: {}", pageable);
        Page<ArchivalTaskEntity> taskPage = taskRepository.findAll(pageable);
        List<ArchivalTaskStatusDTO> dtoList = taskPage.getContent().stream()
                .map(taskMapper::entityToStatusDTO)
                .collect(Collectors.toList());
        PageImpl<ArchivalTaskStatusDTO> dtoPage = new PageImpl<>(dtoList, pageable, taskPage.getTotalElements());
        return ArchivalTaskListResponse.fromPage(dtoPage);
    }

    @Override
    @Transactional
    public ArchivalTaskStatusDTO approveTask(String taskId, TaskApprovalRequest approvalRequest) {
        log.info("Approving archival task ID: {}", taskId);
        ArchivalTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ArchivalTaskNotFoundException(taskId, "approve"));

        if (task.getStatus() != ArchivalStatus.PENDING_APPROVAL) {
            log.warn("Cannot approve task {}: not in PENDING_APPROVAL state (current: {}).", taskId, task.getStatus());
            // Return current status with an error message if desired, or throw specific exception
            ArchivalTaskStatusDTO currentStatusDto = taskMapper.entityToStatusDTO(task);
            currentStatusDto.setErrorMessages(Collections.singletonList("Task is not in a state that can be approved."));
            return currentStatusDto;
        }
        task.setStatus(ArchivalStatus.APPROVED); // Or SUBMITTED to enter processing queue
        if (approvalRequest != null) {
            task.setApprovalComments(approvalRequest.getComments());
        }
        // TODO: Trigger async processing if approval is the gate
        ArchivalTaskEntity savedTask = taskRepository.save(task);
        return taskMapper.entityToStatusDTO(savedTask);
    }

    @Override
    @Transactional
    public ArchivalTaskStatusDTO rejectTask(String taskId, TaskApprovalRequest rejectionRequest) {
        log.info("Rejecting archival task ID: {}", taskId);
        ArchivalTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ArchivalTaskNotFoundException(taskId, "reject"));

        if (task.getStatus() != ArchivalStatus.PENDING_APPROVAL) {
            log.warn("Cannot reject task {}: not in PENDING_APPROVAL state (current: {}).", taskId, task.getStatus());
            ArchivalTaskStatusDTO currentStatusDto = taskMapper.entityToStatusDTO(task);
            currentStatusDto.setErrorMessages(Collections.singletonList("Task is not in a state that can be rejected."));
            return currentStatusDto;
        }
        task.setStatus(ArchivalStatus.REJECTED);
        if (rejectionRequest != null) {
            task.setRejectionComments(rejectionRequest.getComments());
        }
        ArchivalTaskEntity savedTask = taskRepository.save(task);
        return taskMapper.entityToStatusDTO(savedTask);
    }

    @Override
    @Transactional
    public RestoreResponseDTO requestRestore(String taskId, RestoreRequestDTO restoreRequestDto) {
        log.info("Requesting restore for archival task ID: {}", taskId);
        ArchivalTaskEntity task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ArchivalTaskNotFoundException(taskId, "restore request"));

        // Typically, only COMPLETED or ARCHIVED tasks can be restored
        if (task.getStatus() != ArchivalStatus.COMPLETED && task.getStatus() != ArchivalStatus.APPROVED /* if APPROVED implies archived */ ) {
            log.warn("Cannot restore task {}: not in a restorable state (current: {}).", taskId, task.getStatus());
            return RestoreResponseDTO.builder()
                    .archivalTaskId(taskId)
                    .status("NOT_RESTORABLE")
                    .requestedAt(LocalDateTime.now())
                    .message("Archival task is not in a state that allows restoration.")
                    .build();
        }
        
        task.setRestoreRequestDetails(taskMapper.restoreRequestDtoToData(restoreRequestDto));
        task.getRestoreRequestDetails().setRequestedAt(LocalDateTime.now()); // Ensure request time is set
        task.setLastRestoreRequestedAt(LocalDateTime.now());
        task.setLastRestoreStatus(ArchivalStatus.RESTORATION_REQUESTED.name());
        task.setStatus(ArchivalStatus.RESTORATION_REQUESTED); // Update main task status

        // TODO: Trigger async restore process. This process should:
        // 1. Iterate task.getAssetStatuses()
        // 2. For each asset, call cloud provider API to initiate restore from task.assetStatuses[i].archivalLocation
        // 3. Update task.assetStatuses[i].status to RESTORATION_IN_PROGRESS, then RESTORED/FAILED
        // 4. Update task.assetsRestoredSuccessfully etc. counts
        // 5. Update task.status (main) to RESTORATION_IN_PROGRESS, then RESTORED or PARTIALLY_COMPLETED / RESTORATION_FAILED
        
        ArchivalTaskEntity savedTask = taskRepository.save(task);
        log.info("Restore initiated for task {}. New status: {}. Restore Tier: {}", 
                 savedTask.getTaskId(), savedTask.getStatus(), restoreRequestDto.getRestoreTier());

        return RestoreResponseDTO.builder()
                .restoreTaskId(savedTask.getTaskId()) // Using archival task ID as restore task ID for now
                .archivalTaskId(savedTask.getTaskId())
                .status(savedTask.getStatus().name())
                .requestedAt(savedTask.getLastRestoreRequestedAt())
                .message("Restore process initiated.")
                .build();
    }

    @Override
    public void processArchivalAction(java.util.Map<String, Object> event) {
        // Extract relevant information from the event
        String eventId = (String) event.get("eventId");
        String policyId = (String) event.get("policyId");
        String actionType = (String) event.get("actionType");
        String assetId = (String) event.get("assetId");
        
        log.info("Processing archival action for event: {}, policy: {}, asset: {}", eventId, policyId, assetId);
        
        try {
            // Create an archival scope with the asset ID
            ArchivalTaskRequest.ArchivalScope scope = ArchivalTaskRequest.ArchivalScope.builder()
                    .assetIds(java.util.List.of(assetId))
                    .build();
            
            // Create an archival task request based on the policy action
            ArchivalTaskRequest request = ArchivalTaskRequest.builder()
                    .taskName("Auto-archival from policy " + policyId)
                    .scope(scope)
                    .justification("Automated archival triggered by policy engine")
                    .build();
            
            // Submit the archival task
            ArchivalTaskResponse response = submitArchivalTask(request);
            log.info("Successfully created archival task {} for event {}", response.getTaskId(), eventId);
            
        } catch (Exception e) {
            log.error("Failed to process archival action for event {}: {}", eventId, e.getMessage(), e);
            throw new RuntimeException("Failed to process archival action", e);
        }
    }
} 