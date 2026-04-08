package com.campus.eventmanager.catalog.room.application.commands;


import java.util.UUID;

public record UpdateRoomCommand (
        UUID roomId,
        String roomName,
        int capacity
) {
}