package com.dalab.autodelete.mapper;

import com.dalab.autodelete.dto.DeletionTaskRequest;
import com.dalab.autodelete.dto.DeletionTaskResponse;
import com.dalab.autodelete.dto.DeletionTaskStatusDTO;
import com.dalab.autodelete.model.DeletionTaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DeletionTaskMapper {

    DeletionTaskMapper INSTANCE = Mappers.getMapper(DeletionTaskMapper.class);

    // From Request DTO to Entity
    @Mapping(target = "taskId", ignore = true) // taskId is generated in service
    @Mapping(target = "status", ignore = true) // status is set in service
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "totalAssetsInScope", ignore = true)
    @Mapping(target = "assetsProcessedSuccessfully", ignore = true)
    @Mapping(target = "assetsFailedToProcess", ignore = true)
    @Mapping(target = "assetsPendingProcessing", ignore = true)
    @Mapping(target = "assetStatuses", ignore = true)
    @Mapping(target = "errorMessages", ignore = true)
    @Mapping(target = "approvalComments", ignore = true)
    @Mapping(target = "rejectionComments", ignore = true)
    DeletionTaskEntity requestToEntity(DeletionTaskRequest requestDto);

    // From Entity to Response DTO (simple initial response)
    DeletionTaskResponse entityToTaskResponse(DeletionTaskEntity entity);

    // From Entity to Status DTO (detailed status)
    DeletionTaskStatusDTO entityToStatusDTO(DeletionTaskEntity entity);

    // For mapping nested DTOs to nested Entity data classes (if not automatically handled by MapStruct)
    DeletionTaskEntity.DeletionScopeData scopeDtoToData(DeletionTaskRequest.DeletionScope scopeDto);
    DeletionTaskRequest.DeletionScope scopeDataToDto(DeletionTaskEntity.DeletionScopeData scopeData);

    DeletionTaskEntity.DeletionConfigOverrideData overrideDtoToData(DeletionTaskRequest.DeletionConfigOverride overrideDto);
    DeletionTaskRequest.DeletionConfigOverride overrideDataToDto(DeletionTaskEntity.DeletionConfigOverrideData overrideData);
    
    // If AssetDeletionStatusData needs explicit mapping (often MapStruct handles lists of identical beans)
    // List<DeletionTaskEntity.AssetDeletionStatusData> assetStatusDtoListToDataList(List<AssetDeletionStatusDTO> dtoList);
    // List<AssetDeletionStatusDTO> assetStatusDataListToDtoList(List<DeletionTaskEntity.AssetDeletionStatusData> dataList);
} 