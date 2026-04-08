package com.campus.eventmanager.catalog.booking.application.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingDetailsResponse(
        UUID id,
        //EventDetailsResponse
        UUID eventId,
        //RoomDetailsResponse
        UUID roomId,
        Instant startTime,
        Instant endTime
        ) {
}
