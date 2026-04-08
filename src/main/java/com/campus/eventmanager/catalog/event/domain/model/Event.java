package com.campus.eventmanager.catalog.event.domain.model;

import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.InvalidCapacityException;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.InvalidEventDateException;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.event.domain.enums.EventStatus;

import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.User;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Event {

    @EqualsAndHashCode.Include
    private EventId id;

    private Booking booking;

    private Organizer organizer;

    private Set<Attendee> attendees;

    private Set<Role> allowedRoles;

    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    private EventStatus status;

    private int capacity;

    private Room room;

    private EventName name;

    private List<User> waitlistedUsers;

    public Event(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            int capacity,
            Room room,
            EventName name) {
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.capacity = capacity;
        this.room = room;
        this.name = name;
        this.attendees = Set.of();
        this.status = EventStatus.PENDING;
        this.waitlistedUsers = List.of();
    }

    public void setRoom(Room room) {
        if (capacity > room.getCapacity()) {
            throw new InvalidCapacityException("Event capacity cannot exceed room capacity");
        }
        this.room = room;
    }

    public void startDateTime(LocalDateTime startDateTime) {
        if (endDateTime != null && startDateTime.isAfter(endDateTime)) {
            throw new InvalidEventDateException("Event start date cannot be after end date");
        }
        this.startDateTime = startDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        if (startDateTime != null && endDateTime.isBefore(startDateTime)) {
            throw new InvalidEventDateException("Event end date cannot be before start date");
        }
        this.endDateTime = endDateTime;
    }
}
