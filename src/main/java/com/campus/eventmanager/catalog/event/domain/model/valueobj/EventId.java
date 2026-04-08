package com.campus.eventmanager.catalog.event.domain.model.valueobj;


import java.util.UUID;

public record EventId (UUID value) {
    public EventId {
        if (value == null) {
            throw new IllegalArgumentException("EventId cannot be null");
        }
    }

    public EventId() {
        this(UUID.randomUUID());
    }
}
