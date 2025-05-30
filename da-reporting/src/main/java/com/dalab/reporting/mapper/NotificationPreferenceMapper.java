package com.dalab.reporting.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.dalab.reporting.dto.NotificationPreferenceDTO;
import com.dalab.reporting.model.UserNotificationPreference;

@Mapper(componentModel = "spring")
public interface NotificationPreferenceMapper {

    NotificationPreferenceMapper INSTANCE = Mappers.getMapper(NotificationPreferenceMapper.class);

    NotificationPreferenceDTO toDTO(UserNotificationPreference entity);
    UserNotificationPreference toEntity(NotificationPreferenceDTO dto);
    List<NotificationPreferenceDTO> toDTOList(List<UserNotificationPreference> entityList);
} 