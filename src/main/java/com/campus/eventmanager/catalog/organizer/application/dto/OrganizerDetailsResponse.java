package com.campus.eventmanager.catalog.organizer.application.dto;

import java.util.UUID;

public record OrganizerDetailsResponse(
        UUID id,
        UUID userId) {
}
