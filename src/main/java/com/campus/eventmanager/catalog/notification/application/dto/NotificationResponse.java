package com.campus.eventmanager.catalog.notification.application.dto;

import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
    UUID id,
    UUID recipientId,
    String subject,
    String body,
    LocalDateTime sentAt,
    NotificationStatus status
) {}
