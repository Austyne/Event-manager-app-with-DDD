package com.campus.eventmanager.catalog.event.application.commands;

import java.time.LocalDateTime;
import java.util.UUID;

import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.room.domain.model.Room;

public record UpdateEventCommand(
                UUID eventId,
                Organizer organizer,
                LocalDateTime startDateTime,
                LocalDateTime endDateTime,
                int capacity,
                Room room,
                EventName name) {
}
