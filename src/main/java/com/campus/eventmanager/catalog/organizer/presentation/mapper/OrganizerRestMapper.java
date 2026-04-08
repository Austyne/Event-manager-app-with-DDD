package com.campus.eventmanager.catalog.organizer.presentation.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.organizer.application.command.CreateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.DeleteOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.UpdateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.presentation.dto.CreateOrganizerRequest;
import com.campus.eventmanager.catalog.organizer.presentation.dto.UpdateOrganizerRequest;

@Mapper(componentModel = "spring")
public interface OrganizerRestMapper {

    CreateOrganizerCommand toCommand(CreateOrganizerRequest request);

    UpdateOrganizerCommand toCommand(UpdateOrganizerRequest request);

    DeleteOrganizerCommand toCommand(UUID id);

}
