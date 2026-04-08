package com.campus.eventmanager.catalog.attendee.presentation.controller;

import com.campus.eventmanager.catalog.attendee.application.commands.CreateAttendeeCommand;
import com.campus.eventmanager.catalog.attendee.application.dto.AttendeeResponse;
import com.campus.eventmanager.catalog.attendee.application.service.contract.AttendeeCommandService;
import com.campus.eventmanager.catalog.attendee.presentation.dto.CreateAttendeeRequest;
import com.campus.eventmanager.catalog.attendee.presentation.mapper.AttendeePresentationMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendees")
@RequiredArgsConstructor
public class AttendeeController {

    private final AttendeeCommandService attendeeCommandService;
    private final AttendeePresentationMapper attendeePresentationMapper;

    @PostMapping
    public ResponseEntity<AttendeeResponse> createAttendee(@Valid @RequestBody CreateAttendeeRequest request) {
        CreateAttendeeCommand command = attendeePresentationMapper.toCommand(request);
        AttendeeResponse response = attendeeCommandService.createAttendee(command);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
