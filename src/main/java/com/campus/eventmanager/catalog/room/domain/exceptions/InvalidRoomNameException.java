package com.campus.eventmanager.catalog.room.domain.exceptions;

public class InvalidRoomNameException extends RuntimeException {
    public InvalidRoomNameException(String message) {
        super(message);
    }
}