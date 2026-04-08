package com.campus.eventmanager.catalog.notification.application.listener;

import com.campus.eventmanager.catalog.booking.domain.events.SpotAvailableEvent;
import com.campus.eventmanager.catalog.event.domain.events.EventUpdatedEvent;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.notification.application.command.NotificationCommandService;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationListener Tests")
class NotificationListenerTest {

    @Mock
    private NotificationCommandService notificationCommandService;
    @Mock
    private UserQueriesService userQueriesService;

    @InjectMocks
    private NotificationListener notificationListener;

    @Test
    @DisplayName("Should handle EventUpdatedEvent and notify organizer")
    void shouldHandleEventUpdatedEvent() {
        // Given
        Event event = mock(Event.class);
        Organizer organizer = mock(Organizer.class);
        UserId organizerId = new UserId(UUID.randomUUID());
        EventName eventName = new EventName("Test Event");

        given(event.getOrganizer()).willReturn(organizer);
        given(event.getName()).willReturn(eventName);
        given(organizer.getUserId()).willReturn(organizerId);

        UserResponse userResponse = new UserResponse(
                organizerId.value().toString(), "Organizer", "organizer@example.com", Role.TEACHER, UserAccountStatus.ACTIVE
        );
        given(userQueriesService.getUserById(organizerId)).willReturn(userResponse);

        EventUpdatedEvent eventUpdatedEvent = new EventUpdatedEvent(this, event);

        // When
        notificationListener.handleEventUpdated(eventUpdatedEvent);

        // Then
        verify(notificationCommandService).createAndSendNotification(
                eq(organizerId), eq("organizer@example.com"), any(), any()
        );
    }

    @Test
    @DisplayName("Should handle SpotAvailableEvent")
    void shouldHandleSpotAvailableEvent() {
        // Given
        UserId userId = new UserId(UUID.randomUUID());
        User user = new User(userId, "User", new Email("user@example.com"), "password", Role.STUDENT, UserAccountStatus.ACTIVE);
        SpotAvailableEvent event = new SpotAvailableEvent(this, user);

        // When
        notificationListener.handleSpotAvailable(event);

        // Then
        verify(notificationCommandService).createAndSendNotification(
                eq(userId), eq("user@example.com"), any(), any()
        );
    }
}
