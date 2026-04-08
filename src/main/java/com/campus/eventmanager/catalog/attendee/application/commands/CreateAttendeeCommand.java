package com.campus.eventmanager.catalog.attendee.application.commands;

import java.util.UUID;

public record CreateAttendeeCommand(
    UUID userId,
    UUID organizerId
) {}
