package com.campus.eventmanager.catalog.room.domain.exceptions;

public class InvalidRoomIdException extends RuntimeException {
    public InvalidRoomIdException(String message) {
        super(message);
    }
}
