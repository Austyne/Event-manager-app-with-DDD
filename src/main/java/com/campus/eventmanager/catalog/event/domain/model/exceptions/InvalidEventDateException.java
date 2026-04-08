package com.campus.eventmanager.catalog.event.domain.model.exceptions;

public class InvalidEventDateException extends RuntimeException {
    public InvalidEventDateException(String message) {
        super(message);
    }
    
}
