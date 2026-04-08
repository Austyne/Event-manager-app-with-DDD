package com.campus.eventmanager.catalog.room.application.service.contract;

import com.campus.eventmanager.catalog.room.application.dto.AdminRoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.RoomDetailsResponse;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
public interface RoomQueriesService {

    RoomDetailsResponse getRoomById (RoomId id);

    Set<RoomDetailsResponse> getAvailableRooms (Instant time);

    boolean isRoomAvailable (RoomId id, Instant time);

    AdminRoomDetailsResponse getAdminRoomById (RoomId id);

}
