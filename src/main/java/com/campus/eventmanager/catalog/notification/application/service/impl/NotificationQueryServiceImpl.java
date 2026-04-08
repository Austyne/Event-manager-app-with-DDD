package com.campus.eventmanager.catalog.notification.application.service.impl;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.notification.application.mapper.NotificationDTOMapper;
import com.campus.eventmanager.catalog.notification.application.repository.NotificationRepository;
import com.campus.eventmanager.catalog.notification.application.service.contract.NotificationQueryService;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationQueryServiceImpl implements NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final NotificationDTOMapper notificationDTOMapper;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUserNotifications(UserId userId) {
        return notificationRepository.findByRecipientId(userId)
                .stream()
                .map(notificationDTOMapper::toResponse)
                .collect(Collectors.toList());
    }
}
