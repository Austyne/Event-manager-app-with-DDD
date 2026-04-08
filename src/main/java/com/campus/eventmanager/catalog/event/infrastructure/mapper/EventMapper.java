package com.campus.eventmanager.catalog.event.infrastructure.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.event.infrastructure.entity.EventEntity;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Mapper(componentModel = "spring", unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface EventMapper {
    @Mapping(target = "booking", expression = "java(mapToBooking(entity.getBookingId()))")
    @Mapping(target = "organizer", expression = "java(mapToOrganizer(entity.getOrganizerId()))")
    @Mapping(target = "room", expression = "java(mapToRoom(entity.getRoomId()))")
    @Mapping(target = "attendees", ignore = true)
    Event toDomain(EventEntity entity);

    @Mapping(target = "bookingId", expression = "java(mapFromBooking(domain.getBooking()))")
    @Mapping(target = "organizerId", expression = "java(mapFromOrganizer(domain.getOrganizer()))")
    @Mapping(target = "roomId", expression = "java(mapFromRoom(domain.getRoom()))")
    EventEntity toEntity(Event domain);

    default EventId mapToEventId(UUID value) {
        return value != null ? new EventId(value) : null;
    }

    default UUID mapFromEventId(EventId value) {
        return value != null ? value.value() : null;
    }

    default String mapFromEventName(EventName value) {
        return value != null ? value.value() : null;
    }

    default EventName map(String value) {
        return value != null ? new EventName(value) : null;
    }

    default RoomId mapToRoomId(UUID value) {
        return value != null ? new RoomId(value) : null;
    }

    default UUID mapFromRoomId(RoomId value) {
        return value != null ? value.value() : null;
    }

    default UserId mapToUserId(UUID value) {
        return value != null ? new UserId(value) : null;
    }

    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }

    default UUID map(UserId value) {
        return value != null ? value.value() : null;
    }

    default UUID mapFromBookingId(BookingId value) {
        return value != null ? value.value() : null;
    }

    default BookingId mapToBookingId(UUID value) {
        return value != null ? new BookingId(value) : null;
    }

    default Booking mapToBooking(UUID bookingId) {
        if (bookingId == null)
            return null;
        Booking booking = new Booking();
        booking.setId(new BookingId(bookingId));
        return booking;
    }

    default UUID mapFromBooking(Booking booking) {
        return booking != null && booking.getId() != null ? booking.getId().value() : null;
    }

    default Organizer mapToOrganizer(UUID organizerId) {
        if (organizerId == null)
            return null;
        Organizer organizer = new Organizer();
        organizer.setId(new OrganizerId(organizerId));
        return organizer;
    }

    default UUID mapFromOrganizer(Organizer organizer) {
        return organizer != null && organizer.getId() != null ? organizer.getId().value() : null;
    }

    default Room mapToRoom(UUID roomId) {
        if (roomId == null)
            return null;
        Room room = new Room();
        room.setId(new RoomId(roomId));
        return room;
    }

    default UUID mapFromRoom(Room room) {
        return room != null && room.getId() != null ? room.getId().value() : null;
    }
}
