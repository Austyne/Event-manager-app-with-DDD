package com.campus.eventmanager.catalog.room.domain.exceptions;


public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(String message) {
        super(message);
    }
}