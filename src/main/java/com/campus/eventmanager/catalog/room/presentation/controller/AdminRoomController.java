package com.campus.eventmanager.catalog.room.presentation.controller;

import com.campus.eventmanager.catalog.room.application.dto.AdminRoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.service.contract.RoomQueriesService;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


// Admin controller for rooms
@RequestMapping("/api/admin/room")
@RestController
public class AdminRoomController {

    private final RoomQueriesService roomQueriesService;

    public AdminRoomController(RoomQueriesService roomQueriesService) {
        this.roomQueriesService = roomQueriesService;
    }

    // Gets the room with extra metadata which is private for normal users
    @GetMapping("{id}")
    ResponseEntity<AdminRoomDetailsResponse> getRoomById (
        @NotNull @PathVariable UUID id
    ) {
        AdminRoomDetailsResponse response = roomQueriesService
                .getAdminRoomById(
                        new RoomId(id)
                );

        return ResponseEntity.ok(response);
    }


}
