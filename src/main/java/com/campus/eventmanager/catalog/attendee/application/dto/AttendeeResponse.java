package com.campus.eventmanager.catalog.attendee.application.dto;

import java.util.UUID;

import com.campus.eventmanager.catalog.attendee.domain.enums.AttendeeStatus;

public record AttendeeResponse(
    UUID id,
    UUID userId,
    UUID organizerId,
    AttendeeStatus status
) {}
