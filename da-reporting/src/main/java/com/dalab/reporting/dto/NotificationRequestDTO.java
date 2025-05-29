package com.dalab.reporting.dto;

import com.dalab.reporting.model.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class NotificationRequestDTO {
    // Target specific user(s) by their IDs
    private List<UUID> targetUserIds;

    // Or target a specific notification type key (service will find subscribed users)
    private String notificationTypeKey;

    @NotEmpty(message = "At least one notification channel must be specified.")
    private List<NotificationChannel> channels; // e.g., [EMAIL, SLACK]

    @NotBlank(message = "Subject cannot be blank")
    private String subject;

    @NotBlank(message = "Body cannot be blank")
    private String body;

    // Optional: For rich content or structured data in notifications (e.g., Slack blocks, email template model)
    private Map<String, Object> contentModel;

    // Optional: Specific channel configurations to use for this notification, overriding user preferences or defaults.
    // Key: "EMAIL" or "SLACK". Value: Map, e.g. for SLACK: {"targetChannelId": "#alerts"}
    private Map<String, Map<String, String>> channelOverrides;
} 