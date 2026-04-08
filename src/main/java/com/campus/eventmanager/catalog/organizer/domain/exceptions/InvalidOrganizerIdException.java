package com.campus.eventmanager.catalog.organizer.domain.exceptions;

public class InvalidOrganizerIdException extends RuntimeException {
    public InvalidOrganizerIdException(String message) {
        super(message);
    }
}
