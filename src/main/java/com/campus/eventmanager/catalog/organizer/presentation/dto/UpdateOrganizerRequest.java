package com.campus.eventmanager.catalog.organizer.presentation.dto;

import java.util.UUID;

public record UpdateOrganizerRequest(
        UUID id,
        UUID userId) {

}
