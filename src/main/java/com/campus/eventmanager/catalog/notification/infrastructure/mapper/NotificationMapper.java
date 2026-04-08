package com.campus.eventmanager.catalog.notification.infrastructure.mapper;

import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.notification.domain.model.valueobj.NotificationId;
import com.campus.eventmanager.catalog.notification.infrastructure.entity.NotificationEntity;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    Notification toDomain(NotificationEntity entity);
    NotificationEntity toEntity(Notification domain);

    default NotificationId mapToNotificationId(UUID value) {
        return value != null ? new NotificationId(value) : null;
    }
    default UUID mapFromNotificationId(NotificationId value) {
        return value != null ? value.value() : null;
    }

    default UserId mapToUserId(UUID value) {
        return value != null ? new UserId(value) : null;
    }
    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }
}
