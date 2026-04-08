package com.campus.eventmanager.catalog.notification.application.repository;

import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import java.util.List;

public interface NotificationRepository {
    Notification save(Notification notification);
    List<Notification> findByRecipientId(UserId recipientId);
}
