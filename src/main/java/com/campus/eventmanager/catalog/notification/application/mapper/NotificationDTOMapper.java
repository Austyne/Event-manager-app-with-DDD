package com.campus.eventmanager.catalog.notification.application.mapper;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.notification.domain.model.valueobj.NotificationId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface NotificationDTOMapper {
    NotificationResponse toResponse(Notification domain);

    default UUID mapFromNotificationId(NotificationId value) {
        return value != null ? value.value() : null;
    }
    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }
}
