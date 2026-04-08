package com.campus.eventmanager.catalog.notification.infrastructure.persistence;

import com.campus.eventmanager.catalog.notification.application.repository.NotificationRepository;
import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.notification.infrastructure.entity.NotificationEntity;
import com.campus.eventmanager.catalog.notification.infrastructure.mapper.NotificationMapper;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final JpaNotificationRepository jpaNotificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = notificationMapper.toEntity(notification);
        NotificationEntity savedEntity = jpaNotificationRepository.save(entity);
        return notificationMapper.toDomain(savedEntity);
    }

    @Override
    public List<Notification> findByRecipientId(UserId recipientId) {
        return jpaNotificationRepository.findByRecipientId(recipientId.value())
                .stream()
                .map(notificationMapper::toDomain)
                .collect(Collectors.toList());
    }
}
