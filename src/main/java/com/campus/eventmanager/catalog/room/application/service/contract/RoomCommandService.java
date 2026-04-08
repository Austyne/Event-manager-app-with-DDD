package com.campus.eventmanager.catalog.room.application.service.contract;

import com.campus.eventmanager.catalog.room.application.commands.CreateRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.UpdateRoomCommand;
import com.campus.eventmanager.catalog.room.application.dto.CreateRoomResponse;
import com.campus.eventmanager.catalog.room.application.dto.UpdateRoomResponse;
import org.springframework.stereotype.Service;

@Service
public interface RoomCommandService {

    CreateRoomResponse createRoom (CreateRoomCommand command);

    UpdateRoomResponse updateRoom (UpdateRoomCommand command);

    void deleteRoom (DeleteRoomCommand command);
}
