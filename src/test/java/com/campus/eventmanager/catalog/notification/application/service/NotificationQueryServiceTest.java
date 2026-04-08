package com.campus.eventmanager.catalog.notification.application.service;

import com.campus.eventmanager.catalog.notification.application.dto.NotificationResponse;
import com.campus.eventmanager.catalog.notification.application.mapper.NotificationDTOMapper;
import com.campus.eventmanager.catalog.notification.application.repository.NotificationRepository;
import com.campus.eventmanager.catalog.notification.application.service.impl.NotificationQueryServiceImpl;
import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationQueryService Tests")
class NotificationQueryServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private NotificationDTOMapper notificationDTOMapper;

    @InjectMocks
    private NotificationQueryServiceImpl notificationQueryService;

    @Test
    @DisplayName("Should return user notifications")
    void shouldReturnUserNotifications() {
        // Given
        UserId userId = new UserId(UUID.randomUUID());
        Notification notification = new Notification(userId, "Subject", "Body");
        NotificationResponse response = new NotificationResponse(
                UUID.randomUUID(), userId.value(), "Subject", "Body", LocalDateTime.now(), NotificationStatus.SENT
        );

        given(notificationRepository.findByRecipientId(userId)).willReturn(List.of(notification));
        given(notificationDTOMapper.toResponse(notification)).willReturn(response);

        // When
        List<NotificationResponse> results = notificationQueryService.getUserNotifications(userId);

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).subject()).isEqualTo("Subject");
    }
}
