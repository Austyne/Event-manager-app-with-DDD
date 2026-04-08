package com.campus.eventmanager.catalog.room.application.commands;

public record CreateRoomCommand (
        String roomName,
        int capacity
) {
}
