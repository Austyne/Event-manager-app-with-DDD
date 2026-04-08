package com.campus.eventmanager.catalog.attendee.application.repository;

import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;

import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import java.util.Optional;

public interface AttendeeRepository {
    Attendee save(Attendee attendee);
    Optional<Attendee> findById(AttendeeId id);
    Attendee findAttendeeByUserId(UserId id);
}
