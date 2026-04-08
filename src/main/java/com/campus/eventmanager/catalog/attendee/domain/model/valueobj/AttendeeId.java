package com.campus.eventmanager.catalog.attendee.domain.model.valueobj;

import java.util.UUID;

public record AttendeeId(UUID value) {
    public AttendeeId {
        if (value == null) {
            throw new IllegalArgumentException("AttendeeId cannot be null");
        }
    }

    public AttendeeId() {
        this(UUID.randomUUID());
    }
}
