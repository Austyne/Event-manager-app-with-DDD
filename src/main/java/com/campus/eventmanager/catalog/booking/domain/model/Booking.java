package com.campus.eventmanager.catalog.booking.domain.model;

import java.time.Instant;

import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import lombok.*;

@Getter @Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Booking {

    @EqualsAndHashCode.Include
    private BookingId id;

    private EventId eventId;
    private RoomId roomId;

    private Instant startTime;
    private Instant endTime;

    private UserId updatedBy;
    private Instant updatedAt;

    public Booking(EventId eventId, RoomId roomId, Instant startTime, Instant endTime){
        setRoomId(roomId);
        setEventId(eventId);
        setStartTime(startTime);
        setEndTime(endTime);
    }

    public void setStartTime(Instant startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("Start time cannot be null");
        }
        if (this.endTime != null && startTime.isAfter(this.endTime)) {
            throw new IllegalArgumentException("Start time cannot be after end time");
        }
        this.startTime = startTime;
    }


    public void setEndTime(Instant endTime) {
        if (endTime == null) {
            throw new IllegalArgumentException("End time cannot be null");
        }
        if (this.startTime != null && endTime.isBefore(this.startTime)) {
            throw new IllegalArgumentException("End time cannot be before start time");
        }
        this.endTime = endTime;
    }

    public void setEventId(EventId eventId) {
        if (eventId == null) {
            throw new IllegalArgumentException("EventId cannot be null");
        }
        this.eventId = eventId;
    }

    public void setRoomId(RoomId roomId) {
        if (roomId == null) {
            throw new IllegalArgumentException("RoomId cannot be null");
        }
        this.roomId = roomId;
    }

    public boolean isActive() {
        return startTime.isBefore(Instant.now()) && 
            endTime.isAfter(Instant.now());
    }

    public boolean overlaps(Booking other) {
        if (other == null || !this.roomId.equals(other.roomId)) {
            return false;
        }
        return this.startTime.isBefore(other.endTime) && 
            this.endTime.isAfter(other.startTime);
    }
}
