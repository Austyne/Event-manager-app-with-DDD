package com.campus.eventmanager.catalog.notification.application.listener;

import com.campus.eventmanager.catalog.booking.domain.events.SpotAvailableEvent;
import com.campus.eventmanager.catalog.event.domain.events.EventUpdatedEvent;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.notification.application.command.NotificationCommandService;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationCommandService notificationCommandService;
    private final UserQueriesService userQueriesService;

    @Async
    @EventListener
    public void handleEventUpdated(EventUpdatedEvent event) {
        Event domainEvent = event.getEvent();
        log.info("Received EventUpdatedEvent for event: {}", domainEvent.getId());
        
        String subject = "Event Updated";
        String body = "Event " + domainEvent.getName().value() + " has been updated.";

        // Notify Organizer
        if (domainEvent.getOrganizer() != null && domainEvent.getOrganizer().getUserId() != null) {
            UserId organizerId = domainEvent.getOrganizer().getUserId();
            UserResponse organizer = userQueriesService.getUserById(organizerId);
            if (organizer != null) {
                notificationCommandService.createAndSendNotification(organizerId, organizer.email(), subject, body);
            }
        }

        // Notify Attendees
        if (domainEvent.getAttendees() != null) {
            domainEvent.getAttendees().forEach(attendee -> {
                if (attendee.getUserId() != null) {
                    UserId attendeeId = attendee.getUserId();
                    UserResponse user = userQueriesService.getUserById(attendeeId);
                    if (user != null) {
                        notificationCommandService.createAndSendNotification(attendeeId, user.email(), subject, body);
                    }
                }
            });
        }
    }

    @Async
    @EventListener
    public void handleSpotAvailable(SpotAvailableEvent event) {
        log.info("Received SpotAvailableEvent for user: {}", event.getUser().getUserId());
        
        String subject = "Spot Available!";
        String body = "A spot has opened up and you have been promoted from the waitlist.";
        String recipientEmail = event.getUser().getEmail().value();
        UserId recipientId = event.getUser().getUserId();

        notificationCommandService.createAndSendNotification(recipientId, recipientEmail, subject, body);
    }
}
