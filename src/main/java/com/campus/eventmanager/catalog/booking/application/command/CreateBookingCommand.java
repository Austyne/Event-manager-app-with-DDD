package com.campus.eventmanager.catalog.booking.application.command;

import java.time.Instant;
import java.util.UUID;

public record CreateBookingCommand(
        UUID roomId,
        UUID eventId,
        Instant startTime,
        Instant endTime
        ) {
}
