package com.campus.eventmanager.catalog.event.presentation.dto;

import java.time.LocalDateTime;

import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateEventRequest(
        @NotBlank EventName name,
        @NotBlank Organizer organizer,
        @NotNull @Future LocalDateTime startDateTime,
        @NotNull @Future LocalDateTime endDateTime,
        @Min(1) int capacity,
        @NotNull RoomId roomId) {
}
