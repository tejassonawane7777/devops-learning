package com.dalab.autodelete.mapper;

import com.dalab.autodelete.dto.DeletionConfigDTO;
import com.dalab.autodelete.model.DeletionConfigEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DeletionConfigMapper {

    DeletionConfigMapper INSTANCE = Mappers.getMapper(DeletionConfigMapper.class);

    DeletionConfigDTO toDto(DeletionConfigEntity entity);

    DeletionConfigEntity toEntity(DeletionConfigDTO dto);

    void updateEntityFromDto(DeletionConfigDTO dto, @MappingTarget DeletionConfigEntity entity);
} 