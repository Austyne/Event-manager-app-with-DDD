package com.campus.eventmanager.catalog.room.presentation.mapper;

import com.campus.eventmanager.catalog.room.application.commands.CreateRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.UpdateRoomCommand;
import com.campus.eventmanager.catalog.room.presentation.dto.CreateRoomRequest;
import com.campus.eventmanager.catalog.room.presentation.dto.UpdateRoomRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RoomRestMapper {

    CreateRoomCommand toCommand (CreateRoomRequest request);

    @Mapping(target = "roomId", source = "id") // Maps the value
    UpdateRoomCommand toCommand (UUID id, UpdateRoomRequest request);

    @Mapping(target = "roomId", source = "id") // Maps the value
    DeleteRoomCommand toCommand (UUID id);

}
