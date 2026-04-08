package com.campus.eventmanager.catalog.booking.application.command;

import java.util.UUID;

public record DeleteBookingCommand(
        UUID id
        ) {
}
