package com.campus.eventmanager.catalog.room.application.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminRoomDetailsResponse (
        UUID roomId,
        String roomName,
        int capacity,
        UUID updatedBy,
        Instant updatedAt
) {
}