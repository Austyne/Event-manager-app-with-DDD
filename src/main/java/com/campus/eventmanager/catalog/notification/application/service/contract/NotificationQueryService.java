package com.campus.eventmanager.catalog.notification.application.service.contract;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import java.util.List;

public interface NotificationQueryService {
    List<NotificationResponse> getUserNotifications(UserId userId);
}
