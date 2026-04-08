package com.campus.eventmanager.catalog.attendee.application.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campus.eventmanager.catalog.attendee.application.commands.CreateAttendeeCommand;
import com.campus.eventmanager.catalog.attendee.application.dto.AttendeeResponse;
import com.campus.eventmanager.catalog.attendee.application.mapper.AttendeeDTOMapper;
import com.campus.eventmanager.catalog.attendee.application.repository.AttendeeRepository;
import com.campus.eventmanager.catalog.attendee.application.service.contract.AttendeeCommandService;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendeeCommandServiceImpl implements AttendeeCommandService {

    private final AttendeeRepository attendeeRepository;
    private final AttendeeDTOMapper attendeeDTOMapper;

    @Override
    @Transactional
    public AttendeeResponse createAttendee(CreateAttendeeCommand command) {
        Attendee attendee = new Attendee(
            new UserId(command.userId()),
            command.organizerId() != null ? new OrganizerId(command.organizerId()) : null
        );
        
        Attendee savedAttendee = attendeeRepository.save(attendee);
        return attendeeDTOMapper.toResponse(savedAttendee);
    }
}
