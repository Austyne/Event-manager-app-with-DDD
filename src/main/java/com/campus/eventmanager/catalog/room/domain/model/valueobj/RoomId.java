package com.campus.eventmanager.catalog.room.domain.model.valueobj;

import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomIdException;

import java.util.UUID;

public record RoomId (UUID value) {

    public RoomId {
        if (value == null)
            throw new InvalidRoomIdException("Room value cannot be null");
    }

    public RoomId() {
        this(UUID.randomUUID());
    }

}
