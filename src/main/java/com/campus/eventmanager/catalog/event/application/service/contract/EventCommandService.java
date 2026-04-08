package com.campus.eventmanager.catalog.event.application.service.contract;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.event.application.commands.AddAttendeeCommand;
// import com.campus.eventmanager.catalog.event.application.commands.AddAttendeeCommand;
import com.campus.eventmanager.catalog.event.application.commands.CreateEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.UpdateEventCommand;
import com.campus.eventmanager.catalog.event.application.dto.CreateEventResponse;
import com.campus.eventmanager.catalog.event.application.dto.UpdateEventResponse;

@Service
public interface EventCommandService {
    CreateEventResponse createEvent(CreateEventCommand command);

    UpdateEventResponse updateEvent(UpdateEventCommand command);

    void deleteEvent(DeleteEventCommand command);
    
    String addAttendee(AddAttendeeCommand command);


}
