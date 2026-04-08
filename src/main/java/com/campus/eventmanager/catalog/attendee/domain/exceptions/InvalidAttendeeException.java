package com.campus.eventmanager.catalog.attendee.domain.exceptions;

public class InvalidAttendeeException extends RuntimeException {
    public InvalidAttendeeException(String message) {
        super(message);
    }
}
