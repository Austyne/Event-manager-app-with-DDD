package com.campus.eventmanager.catalog.notification.presentation.dto;

import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationWebResponse(
    UUID id,
    String subject,
    String body,
    LocalDateTime sentAt,
    NotificationStatus status
) {}
