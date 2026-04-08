package com.campus.eventmanager.catalog.attendee.application.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.attendee.application.dto.AttendeeResponse;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Mapper(componentModel = "spring")
public interface AttendeeDTOMapper {
    AttendeeResponse toResponse(Attendee domain);

    default UUID mapFromAttendeeId(AttendeeId value) {
        return value != null ? value.value() : null;
    }
    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }
    default UUID mapFromOrganizerId(OrganizerId value) {
        return value != null ? value.value() : null;
    }
}
