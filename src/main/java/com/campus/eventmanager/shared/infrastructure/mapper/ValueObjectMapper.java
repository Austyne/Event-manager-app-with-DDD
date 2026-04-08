package com.campus.eventmanager.shared.infrastructure.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Mapper(componentModel = "spring")
public interface ValueObjectMapper {

    default EventId mapToEventId(UUID value) {
        return value != null ? new EventId(value) : null;
    }

    default UUID mapFromEventId(EventId value) {
        return value != null ? value.value() : null;
    }

    default RoomId mapToRoomId(UUID value) {
        return value != null ? new RoomId(value) : null;
    }

    default UUID mapFromRoomId(RoomId value) {
        return value != null ? value.value() : null;
    }

    default BookingId mapToBookingId(UUID value) {
        return value != null ? new BookingId(value) : null;
    }

    default UUID mapFromBookingId(BookingId value) {
        return value != null ? value.value() : null;
    }

    default UUID mapFromUserId(UserId userId) {
        return userId != null ? userId.value() : null;
    }

    default UserId mapToUserId(UUID userId) {
        return userId != null ? new UserId(userId) : null;
    }

    default OrganizerId mapToOrganizerId(UUID value) {
        return value != null ? new OrganizerId(value) : null;
    }

    default UUID mapFromOrganizerId(OrganizerId value) {
        return value != null ? value.value() : null;
    }
}
