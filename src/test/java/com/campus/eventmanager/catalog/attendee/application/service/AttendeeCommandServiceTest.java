package com.campus.eventmanager.catalog.attendee.application.service;

import com.campus.eventmanager.catalog.attendee.application.commands.CreateAttendeeCommand;
import com.campus.eventmanager.catalog.attendee.application.dto.AttendeeResponse;
import com.campus.eventmanager.catalog.attendee.application.mapper.AttendeeDTOMapper;
import com.campus.eventmanager.catalog.attendee.application.repository.AttendeeRepository;
import com.campus.eventmanager.catalog.attendee.application.service.impl.AttendeeCommandServiceImpl;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("AttendeeCommandService Tests")
class AttendeeCommandServiceTest {

    @Mock
    private AttendeeRepository attendeeRepository;
    @Mock
    private AttendeeDTOMapper attendeeDTOMapper;

    @InjectMocks
    private AttendeeCommandServiceImpl attendeeCommandService;

    private UserId userId;
    private OrganizerId organizerId;

    @BeforeEach
    void setUp() {
        userId = new UserId(UUID.randomUUID());
        organizerId = new OrganizerId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Should create attendee successfully")
    void shouldCreateAttendeeSuccessfully() {
        // Given
        CreateAttendeeCommand command = new CreateAttendeeCommand(userId.value(), organizerId.value());
        Attendee savedAttendee = new Attendee(userId, organizerId);
        AttendeeResponse expectedResponse = new AttendeeResponse(UUID.randomUUID(), userId.value(), organizerId.value(), null);

        given(attendeeRepository.save(any(Attendee.class))).willReturn(savedAttendee);
        given(attendeeDTOMapper.toResponse(savedAttendee)).willReturn(expectedResponse);

        // When
        AttendeeResponse response = attendeeCommandService.createAttendee(command);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.userId()).isEqualTo(userId.value());
        verify(attendeeRepository).save(any(Attendee.class));
    }
}
