package com.campus.eventmanager.catalog.room.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record CreateRoomRequest(
        @NotBlank String roomName,
        @Min(1) int capacity
){
}
