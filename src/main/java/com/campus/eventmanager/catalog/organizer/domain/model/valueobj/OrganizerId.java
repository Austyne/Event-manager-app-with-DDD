package com.campus.eventmanager.catalog.organizer.domain.model.valueobj;

import java.util.UUID;

import com.campus.eventmanager.catalog.organizer.domain.exceptions.InvalidOrganizerIdException;

public record OrganizerId(UUID value) {

    public OrganizerId {

        if (value == null) {
            throw new InvalidOrganizerIdException("Organizer value cannot be null");
        }
    }

    public static OrganizerId generate() {
        return new OrganizerId(UUID.randomUUID());
    }
}
