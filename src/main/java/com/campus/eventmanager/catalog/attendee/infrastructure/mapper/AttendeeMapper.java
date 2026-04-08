package com.campus.eventmanager.catalog.attendee.infrastructure.mapper;

import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;
import com.campus.eventmanager.catalog.attendee.infrastructure.entity.AttendeeEntity;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AttendeeMapper {
    Attendee toDomain(AttendeeEntity entity);
    AttendeeEntity toEntity(Attendee domain);

    default AttendeeId mapToAttendeeId(UUID value) {
        return value != null ? new AttendeeId(value) : null;
    }
    default UUID mapFromAttendeeId(AttendeeId value) {
        return value != null ? value.value() : null;
    }

    default UserId mapToUserId(UUID value) {
        return value != null ? new UserId(value) : null;
    }
    default UUID mapFromUserId(UserId value) {
        return value != null ? value.value() : null;
    }

    default OrganizerId mapToOrganizerId(UUID value) {
        return value != null ? new OrganizerId(value) : null;
    }
    default UUID mapFromOrganizerId(OrganizerId value) {
        return value != null ? value.value() : null;
    }
}
