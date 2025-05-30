package com.dalab.reporting.service.notification;

import com.dalab.reporting.dto.NotificationRequestDTO;
import com.dalab.reporting.model.NotificationChannel;
import com.dalab.reporting.model.UserNotificationPreference;

public interface INotificationProvider {
    NotificationChannel getChannelType();
    void send(UserNotificationPreference preference, NotificationRequestDTO request); // Send based on user preference
    void sendDirect(NotificationRequestDTO request, String targetAddress); // Send directly, e.g. email address or Slack channel ID
} 