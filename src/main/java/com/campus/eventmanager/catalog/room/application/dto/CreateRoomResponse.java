package com.campus.eventmanager.catalog.room.application.dto;

import java.util.UUID;

public record CreateRoomResponse (
        UUID roomId,
        String roomName,
        int capacity

) {
}
