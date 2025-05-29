package com.dalab.reporting.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.dalab.reporting.model.NotificationChannel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NotificationPreferenceDTO {
    private UUID id;

    @NotNull(message = "User ID cannot be null")
    private UUID userId;

    @NotBlank(message = "Notification type key cannot be blank")
    @Size(max = 100, message = "Notification type key must be less than 100 characters")
    private String notificationTypeKey;

    @NotNull(message = "Channel cannot be null")
    private NotificationChannel channel;

    private boolean enabled;

    private Map<String, String> channelConfiguration;

    private Instant createdAt;
    private Instant updatedAt;
} 