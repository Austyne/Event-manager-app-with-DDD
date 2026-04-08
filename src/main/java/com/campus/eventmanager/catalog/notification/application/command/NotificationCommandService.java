package com.campus.eventmanager.catalog.notification.application.command;

import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

public interface NotificationCommandService {
    void createAndSendNotification(UserId recipientId, String recipientEmail, String subject, String body);
}
