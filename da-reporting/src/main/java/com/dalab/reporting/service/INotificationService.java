package com.dalab.reporting.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dalab.reporting.dto.NotificationPreferenceDTO;
import com.dalab.reporting.dto.NotificationRequestDTO;

public interface INotificationService {

    // Notification Preference Management
    NotificationPreferenceDTO saveNotificationPreference(NotificationPreferenceDTO preferenceDTO);
    List<NotificationPreferenceDTO> getNotificationPreferencesByUserId(UUID userId);
    NotificationPreferenceDTO getNotificationPreferenceById(UUID preferenceId);
    Page<NotificationPreferenceDTO> getAllNotificationPreferences(Pageable pageable); // Admin endpoint
    void deleteNotificationPreference(UUID preferenceId);

    // Send Notifications
    void sendNotification(NotificationRequestDTO notificationRequest);

    // Test Notification (e.g., for a user to test their setup)
    // This might take a simplified DTO or just user ID and channel
    void sendTestNotification(UUID userId, String channelName); // channelName like "EMAIL" or "SLACK"

} 