package com.campus.eventmanager.catalog.event.presentation.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campus.eventmanager.catalog.event.application.commands.AddAttendeeCommand;
import com.campus.eventmanager.catalog.event.application.commands.CreateEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.UpdateEventCommand;
import com.campus.eventmanager.catalog.event.application.dto.AttendEventRequest;
import com.campus.eventmanager.catalog.event.application.dto.CreateEventResponse;
import com.campus.eventmanager.catalog.event.application.dto.EventDetailsResponse;
import com.campus.eventmanager.catalog.event.application.dto.UpdateEventResponse;
import com.campus.eventmanager.catalog.event.application.service.contract.EventCommandService;
import com.campus.eventmanager.catalog.event.application.service.contract.EventQueriesService;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RequestMapping("/api/event")
@RestController
public class EventController {
    private final EventCommandService eventCommandService;
    private final EventQueriesService eventQueriesService;

    public EventController(
            EventCommandService eventCommandService,
            EventQueriesService eventQueriesService) {
        this.eventCommandService = eventCommandService;
        this.eventQueriesService = eventQueriesService;
    }

    @GetMapping("/{id}")
    public EventDetailsResponse getEventByid(@PathVariable EventId id) {
        return eventQueriesService.getEventById(id);
    }

    @GetMapping()
    public List<EventDetailsResponse> getAllEvents() {
        return eventQueriesService.getAllEvents();
    }

    @PostMapping()
    public CreateEventResponse createEvent(@Valid @RequestBody CreateEventCommand command) {
        return eventCommandService.createEvent(command);
    }

    @PutMapping("/{id}")
    public UpdateEventResponse updateEvent(@PathVariable EventId id, @Valid @RequestBody UpdateEventCommand command) {
        if (!id.equals(new EventId(command.eventId()))) {
            throw new IllegalArgumentException("Path variable id does not match command eventId");
        }
        return eventCommandService.updateEvent(command);
    }

    @DeleteMapping("/{id}")
    public void deleteEventById(@PathVariable EventId id) {
        DeleteEventCommand command = new DeleteEventCommand(id);
        eventCommandService.deleteEvent(command);
    }

    @PostMapping("/attendEvent")
    public String attendEvent(@RequestBody AttendEventRequest request) {
        AddAttendeeCommand command = new AddAttendeeCommand(request.eventId());
       return eventCommandService.addAttendee(command);
    }

}
