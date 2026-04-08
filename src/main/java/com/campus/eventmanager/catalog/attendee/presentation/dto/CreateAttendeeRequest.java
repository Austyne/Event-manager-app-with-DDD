package com.campus.eventmanager.catalog.attendee.presentation.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateAttendeeRequest(
    @NotNull UUID userId,
    UUID organizerId
) {}
