package com.campus.eventmanager.catalog.notification.presentation.mapper;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.notification.presentation.dto.NotificationWebResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationRestMapper {
    NotificationWebResponse toWebResponse(NotificationResponse response);
}
