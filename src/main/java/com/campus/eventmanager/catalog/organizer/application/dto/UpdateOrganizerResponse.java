package com.campus.eventmanager.catalog.organizer.application.dto;

import java.util.UUID;

public record UpdateOrganizerResponse(
        UUID id,
        UUID userId) {

}
