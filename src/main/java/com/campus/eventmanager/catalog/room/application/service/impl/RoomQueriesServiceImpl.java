package com.campus.eventmanager.catalog.room.application.service.impl;

import com.campus.eventmanager.catalog.room.application.dto.AdminRoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.RoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.mapper.RoomDTOMapper;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.application.service.contract.RoomQueriesService;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Transactional(readOnly = true)
@Service
public class RoomQueriesServiceImpl implements RoomQueriesService {

    private final RoomRepository roomRepository;
    private final RoomDTOMapper roomDTOMapper;
    private final CurrentUserProvider currentUserProvider;


    public RoomQueriesServiceImpl(
            RoomRepository roomRepository,
            RoomDTOMapper roomDTOMapper,
            CurrentUserProvider currentUserProvider
    ) {
        this.roomRepository = roomRepository;
        this.roomDTOMapper = roomDTOMapper;
        this.currentUserProvider = currentUserProvider;
    }

    private void validateUserIsNotStudent() {
        if (currentUserProvider.hasRole(Role.STUDENT)) {
            throw new UnauthorizedActionException("Access denied");
        }
    }

    @Override
    public RoomDetailsResponse getRoomById(RoomId id) {
        Room room =  roomRepository.getRoomById(id)
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));

        log.info("Returning room with id {}", id.value());
        return roomDTOMapper
                .toDetailsResponse(room);
    }

    @Override
    public Set<RoomDetailsResponse> getAvailableRooms(Instant time) {
        validateUserIsNotStudent();

        log.info("Returning available rooms");

        Set<Room> room = roomRepository
                .getAvailableRooms(time);

        if (room.isEmpty())
            return Set.of();

        return room.stream()
                .map(roomDTOMapper::toDetailsResponse)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isRoomAvailable(RoomId id, Instant time) {
        validateUserIsNotStudent();
        return roomRepository
                .isRoomAvailable(id, time);
    }

    @Override
    public AdminRoomDetailsResponse getAdminRoomById(RoomId id) {
        // Check if the actual user is admin
        if (!currentUserProvider.hasRole(Role.ADMIN)) {
            throw new UnauthorizedActionException("Access denied");
        }
        log.info("ADMIN verified");

        Room room = roomRepository.getRoomById(id)
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));

        log.info("Returning details for room: {}", id.value());
        return roomDTOMapper
                .toAdminDetailsResponse(room);
    }

}
