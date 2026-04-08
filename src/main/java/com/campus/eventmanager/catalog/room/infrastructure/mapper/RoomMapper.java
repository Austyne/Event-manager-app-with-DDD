package com.campus.eventmanager.catalog.room.infrastructure.mapper;

import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.room.infrastructure.entity.RoomEntity;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    Room toDomain (RoomEntity entity);

    RoomEntity toEntity (Room domain);

    default RoomId mapToRoomId(UUID value) {
        return value != null ? new RoomId(value) : null;
    }
    default UUID mapFromRoomId(RoomId value) {
        return value != null ? value.value() : null;
    }

    default RoomName mapToRoomName(String value) {
        return value != null ? new RoomName(value) : null;
    }
    default String mapFromRoomName(RoomName value) {
        return value != null ? value.value() : null;
    }

    default UserId mapToUserId(UUID value) {
        return value != null ? new UserId(value) : null;
    }
    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }

}
