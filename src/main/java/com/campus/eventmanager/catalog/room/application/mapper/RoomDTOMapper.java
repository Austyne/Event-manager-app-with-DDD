package com.campus.eventmanager.catalog.room.application.mapper;


import com.campus.eventmanager.catalog.room.application.dto.AdminRoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.CreateRoomResponse;
import com.campus.eventmanager.catalog.room.application.dto.RoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.UpdateRoomResponse;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RoomDTOMapper {

    @Mapping(target = "roomId", source = "id")
    @Mapping(target = "roomName", source = "name")
    CreateRoomResponse toCreateResponse(Room domain);

    @Mapping(target = "roomId", source = "id")
    @Mapping(target = "roomName", source = "name")
    UpdateRoomResponse toUpdateResponse(Room domain);

    @Mapping(target = "roomId", source = "id")
    @Mapping(target = "roomName", source = "name")
    RoomDetailsResponse toDetailsResponse(Room domain);

    @Mapping(target = "roomId", source = "id")
    @Mapping(target = "roomName", source = "name")
    AdminRoomDetailsResponse toAdminDetailsResponse(Room domain);

    default UUID map(UserId id) {
        return id != null ? id.value() : null;
    }

    default UUID map(RoomId id) {
        return id != null ? id.value() : null;
    }

    default String map(RoomName name) {
        return name != null ? name.value() : null;
    }
}
