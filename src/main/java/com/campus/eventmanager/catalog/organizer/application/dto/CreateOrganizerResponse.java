package com.campus.eventmanager.catalog.organizer.application.dto;

import java.util.UUID;

public record CreateOrganizerResponse(
        UUID id,
        UUID userId) {
}
