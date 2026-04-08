package com.campus.eventmanager.catalog.room.application.repository;

import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RoomRepository {

    Optional<Room> getRoomById (RoomId id);

    boolean existsRoomByName(RoomName name);

    boolean isRoomAvailable(RoomId id, Instant time);

    Set<Room> getAvailableRooms(Instant time);

    Room save(Room room);

    void delete(RoomId id);
}
