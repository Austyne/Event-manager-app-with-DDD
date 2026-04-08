package com.campus.eventmanager.catalog.event.domain.model.valueobj;

public record EventName(String value) {
    public EventName {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Event name cannot be empty");
    }
    
}
