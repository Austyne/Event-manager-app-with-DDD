package com.campus.eventmanager.catalog.room.application.dto;

import java.util.UUID;


public record UpdateRoomResponse (
        UUID roomId,
        String roomName,
        int capacity

) {
}