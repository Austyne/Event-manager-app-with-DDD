package com.campus.eventmanager.catalog.booking.application.dto;

import java.time.Instant;
import java.util.UUID;

import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;

public record CreateBookingResponse(
        BookingId id,
        //EventDetailsResponse
        UUID eventId,
        //RoomDetailsResponse
        UUID roomId,
        Instant startTime,
        Instant endTime
        ) {
}
