package com.campus.eventmanager.catalog.room.domain.model.valueobj;

import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomNameException;

public record RoomName (String value) {
    public RoomName {
        if (value == null || value.isBlank())
            throw new InvalidRoomNameException("Room value cannot be empty");
        if (value.length() < 3)
            throw new InvalidRoomNameException("Room value must have at least 3 characters");
    }
}
