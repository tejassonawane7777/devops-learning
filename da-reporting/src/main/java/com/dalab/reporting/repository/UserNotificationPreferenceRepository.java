package com.dalab.reporting.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserNotificationPreferenceRepository extends JpaRepository<UserNotificationPreference, UUID>, JpaSpecificationExecutor<UserNotificationPreference> {
    List<UserNotificationPreference> findByUserId(UUID userId);
    Optional<UserNotificationPreference> findByUserIdAndNotificationTypeKeyAndChannel(UUID userId, String notificationTypeKey, NotificationChannel channel);
    List<UserNotificationPreference> findByNotificationTypeKeyAndChannelAndEnabled(String notificationTypeKey, NotificationChannel channel, boolean enabled);
    List<UserNotificationPreference> findByUserIdAndEnabled(UUID userId, boolean enabled);
} 