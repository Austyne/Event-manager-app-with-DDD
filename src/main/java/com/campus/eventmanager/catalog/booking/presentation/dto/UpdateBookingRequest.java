package com.campus.eventmanager.catalog.booking.presentation.dto;

import java.time.Instant;
import java.util.UUID;

import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;

@Validated
public record UpdateBookingRequest(
        @NotNull UUID id,
        @NotNull UUID roomId,
        @NotNull UUID eventId,
        @NotNull Instant startTime,
        @NotNull Instant endTime
        ) {
}
