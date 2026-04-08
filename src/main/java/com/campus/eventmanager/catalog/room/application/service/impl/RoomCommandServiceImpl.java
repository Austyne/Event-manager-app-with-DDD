package com.campus.eventmanager.catalog.room.application.service.impl;

import com.campus.eventmanager.catalog.room.application.commands.CreateRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.UpdateRoomCommand;
import com.campus.eventmanager.catalog.room.application.dto.CreateRoomResponse;
import com.campus.eventmanager.catalog.room.application.dto.UpdateRoomResponse;
import com.campus.eventmanager.catalog.room.application.mapper.RoomDTOMapper;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.application.service.contract.RoomCommandService;
import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomNameException;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional
@Service
public class RoomCommandServiceImpl implements RoomCommandService {

    private final RoomRepository roomRepository;
    private final RoomDTOMapper roomDTOMapper;
    private final CurrentUserProvider currentUserProvider;

    public RoomCommandServiceImpl(
            RoomRepository roomRepository,
            RoomDTOMapper roomDTOMapper,
            CurrentUserProvider currentUserProvider
    ) {
        this.roomRepository = roomRepository;
        this.roomDTOMapper = roomDTOMapper;
        this.currentUserProvider = currentUserProvider;
    }

    private UserId validateCreateAccess() {
        log.info("Validating user roles");

        // Check for user role
        if (currentUserProvider.hasRole(Role.STUDENT)) {
            throw new UnauthorizedActionException("Students cannot create rooms");
        }

        log.info("User validated");
        return currentUserProvider.getCurrentUserId();
    }

    private void checkUniqueRoomName (RoomName name) {
        // Check if room value exists
        if (roomRepository.existsRoomByName(name)) {
            throw new InvalidRoomNameException("Room value already in use");
        }
    }

    @Override
    public CreateRoomResponse createRoom(CreateRoomCommand command) {
        // Check value user is authorized and get his value
        UserId userId = validateCreateAccess();

        // Verifies the room value is unique
        checkUniqueRoomName(
                new RoomName(command.roomName())
        );

        // Create the domain room
        var room = new Room(
                new RoomName(command.roomName()),
                command.capacity(),
                userId
        );

        // Save it
        log.info("Saving room");
        Room createdRoom = roomRepository.save(room);

        log.info("Generating response");
        // Map domain to response
        return roomDTOMapper
                .toCreateResponse(createdRoom);
    }

    @Override
    public UpdateRoomResponse updateRoom(UpdateRoomCommand command) {
        UserId userId = validateCreateAccess();

        // Fetch the room
        Room room = roomRepository.getRoomById(
                new RoomId(command.roomId())
        )
        .orElseThrow(
                () -> new RoomNotFoundException("Room not found")
        );

        // Check and updates if necessary
         boolean hasChanged = room.update(
                 new RoomName(command.roomName()),
                 command.capacity(),
                 userId
         );

        // Returns the same object the user sent
        if (!hasChanged) {
             return roomDTOMapper
                     .toUpdateResponse(room);
        }

        // Check if new room value it's available
        checkUniqueRoomName(room.getName());

        // Save changes
        Room updatedRoom = roomRepository
                .save(room);

        return roomDTOMapper
                .toUpdateResponse(updatedRoom);
    }

    @Override
    public void deleteRoom (DeleteRoomCommand command) {
        validateCreateAccess();

        // Fetch the room
        Room room = roomRepository.getRoomById(
                        new RoomId(command.roomId())
                )
                .orElseThrow(
                        () -> new RoomNotFoundException("Room not found")
                );

        roomRepository.delete(room.getId());
    }
}
