package com.campus.eventmanager.catalog.room.presentation.controller;

import com.campus.eventmanager.catalog.room.application.commands.CreateRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.UpdateRoomCommand;
import com.campus.eventmanager.catalog.room.application.dto.RoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.UpdateRoomResponse;
import com.campus.eventmanager.catalog.room.application.service.contract.RoomCommandService;
import com.campus.eventmanager.catalog.room.application.service.contract.RoomQueriesService;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.presentation.dto.CreateRoomRequest;
import com.campus.eventmanager.catalog.room.application.dto.CreateRoomResponse;
import com.campus.eventmanager.catalog.room.presentation.dto.UpdateRoomRequest;
import com.campus.eventmanager.catalog.room.presentation.mapper.RoomRestMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@RequestMapping("/api/room")
@RestController
public class RoomController {

    private final RoomRestMapper roomRestMapper;
    private final RoomCommandService roomCommandService;
    private final RoomQueriesService roomQueriesService;

    public RoomController(
            RoomRestMapper roomRestMapper,
            RoomCommandService roomCommandService,
            RoomQueriesService roomQueriesService) {
        this.roomRestMapper = roomRestMapper;
        this.roomCommandService = roomCommandService;
        this.roomQueriesService = roomQueriesService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomDetailsResponse> getRoomById (
            @NotNull @PathVariable UUID id
    ) {
        RoomDetailsResponse response = roomQueriesService
                .getRoomById(
                        new RoomId(id)
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Set<RoomDetailsResponse>> getAvailableRooms (
            @NotNull @RequestParam Instant startDate
    ) {
        Set<RoomDetailsResponse> response = roomQueriesService
                .getAvailableRooms(startDate);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CreateRoomResponse> createRoom (
        @Valid @RequestBody CreateRoomRequest request
    ) {
        CreateRoomCommand command = roomRestMapper
                .toCommand(request);

        CreateRoomResponse response = roomCommandService
                .createRoom(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UpdateRoomResponse> updateRoom (
            @NotNull @PathVariable UUID id,
        @Valid @RequestBody UpdateRoomRequest request
    ) {
        UpdateRoomCommand command = roomRestMapper
                .toCommand(id, request);

        UpdateRoomResponse response = roomCommandService
                .updateRoom(command);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom (
            @NotNull @PathVariable UUID id
    ) {
        DeleteRoomCommand command = roomRestMapper
                .toCommand(id);

        roomCommandService.deleteRoom(command);

        return ResponseEntity
                .noContent()
                .build();
    }

}
