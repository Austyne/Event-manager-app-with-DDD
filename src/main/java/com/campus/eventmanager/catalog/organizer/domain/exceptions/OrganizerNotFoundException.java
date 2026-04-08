package com.campus.eventmanager.catalog.organizer.domain.exceptions;

public class OrganizerNotFoundException extends RuntimeException {
    public OrganizerNotFoundException(String message) {
        super(message);
    }
}
