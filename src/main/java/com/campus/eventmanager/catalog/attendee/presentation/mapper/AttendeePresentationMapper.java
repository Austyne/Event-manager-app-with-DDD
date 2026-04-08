package com.campus.eventmanager.catalog.attendee.presentation.mapper;

import com.campus.eventmanager.catalog.attendee.application.commands.CreateAttendeeCommand;
import com.campus.eventmanager.catalog.attendee.presentation.dto.CreateAttendeeRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttendeePresentationMapper {
    CreateAttendeeCommand toCommand(CreateAttendeeRequest request);
}
