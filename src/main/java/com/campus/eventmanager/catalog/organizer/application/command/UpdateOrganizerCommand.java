package com.campus.eventmanager.catalog.organizer.application.command;

import java.util.List;
import java.util.UUID;

public record UpdateOrganizerCommand(
        UUID id,
        UUID userId) {

}
