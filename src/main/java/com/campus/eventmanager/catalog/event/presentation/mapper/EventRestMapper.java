package com.campus.eventmanager.catalog.event.presentation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.campus.eventmanager.catalog.event.application.commands.CreateEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.UpdateEventCommand;
import com.campus.eventmanager.catalog.event.presentation.dto.CreateEventRequets;
import com.campus.eventmanager.catalog.event.presentation.dto.DeletEventRequest;
import com.campus.eventmanager.catalog.event.presentation.dto.UpdateEventRequest;

import com.campus.eventmanager.catalog.room.domain.model.Room;

import java.util.UUID;

@Mapper(componentModel = "spring") // Delete this for creating normal mapper without mapstruct
public interface EventRestMapper {

    @Mapping(target = "room", source = "room")
    @Mapping(target = "capacity", source = "request.capacity")
    @Mapping(target = "name", source = "request.name")
    // @Mapping(target = "organizer", source = "request.organizer")
    @Mapping(target = "startDateTime", source = "request.startDateTime")
    @Mapping(target = "endDateTime", source = "request.endDateTime")
    CreateEventCommand toCommand(CreateEventRequets request, Room room);

    @Mapping(target = "eventId", source = "eventId")
    @Mapping(target = "room", source = "room")
    @Mapping(target = "capacity", source = "request.capacity")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "organizer", source = "request.organizer")
    @Mapping(target = "startDateTime", source = "request.startDateTime")
    @Mapping(target = "endDateTime", source = "request.endDateTime")
    UpdateEventCommand toCommand(UUID eventId, UpdateEventRequest request, Room room);

    DeleteEventCommand toCommand(DeletEventRequest request);
}
