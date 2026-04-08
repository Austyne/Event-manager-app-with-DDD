package com.campus.eventmanager.catalog.attendee.application.service.contract;

import com.campus.eventmanager.catalog.attendee.application.commands.CreateAttendeeCommand;
import com.campus.eventmanager.catalog.attendee.application.dto.AttendeeResponse;

public interface AttendeeCommandService {
    AttendeeResponse createAttendee(CreateAttendeeCommand command);
}
