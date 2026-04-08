package com.campus.eventmanager.catalog.room.application.commands;

import java.util.UUID;


public record DeleteRoomCommand (
        UUID roomId
) {
}