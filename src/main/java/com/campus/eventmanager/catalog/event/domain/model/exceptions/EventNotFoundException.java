package com.campus.eventmanager.catalog.event.domain.model.exceptions;

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException (String message) {
        super(message);
    }
    
}
