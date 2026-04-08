package com.campus.eventmanager.catalog.notification.application.service;

import com.campus.eventmanager.catalog.notification.application.repository.NotificationRepository;
import com.campus.eventmanager.catalog.notification.application.service.EmailService;
import com.campus.eventmanager.catalog.notification.application.service.impl.NotificationCommandServiceImpl;
import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationCommandService Tests")
class NotificationCommandServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationCommandServiceImpl notificationCommandService;

    @Test
    @DisplayName("Should create and send notification successfully")
    void shouldCreateAndSendNotificationSuccessfully() {
        // Given
        UserId recipientId = new UserId(UUID.randomUUID());
        String email = "test@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        // When
        notificationCommandService.createAndSendNotification(recipientId, email, subject, body);

        // Then
        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(2)).save(notificationCaptor.capture());
        verify(emailService).sendEmail(eq(email), eq(subject), eq(body));

        Notification finalNotification = notificationCaptor.getAllValues().get(1);
        assertThat(finalNotification.getStatus()).isEqualTo(NotificationStatus.SENT);
    }

    @Test
    @DisplayName("Should handle email sending failure")
    void shouldHandleEmailSendingFailure() {
        // Given
        UserId recipientId = new UserId(UUID.randomUUID());
        String email = "test@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        doThrow(new RuntimeException("Email failed")).when(emailService).sendEmail(any(), any(), any());

        // When
        notificationCommandService.createAndSendNotification(recipientId, email, subject, body);

        // Then
        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(2)).save(notificationCaptor.capture());

        Notification finalNotification = notificationCaptor.getAllValues().get(1);
        assertThat(finalNotification.getStatus()).isEqualTo(NotificationStatus.FAILED);
    }
}
