package com.campus.eventmanager.catalog.organizer.application.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.campus.eventmanager.catalog.organizer.application.command.CreateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.DeleteOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.UpdateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.dto.CreateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.UpdateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.mapper.OrganizerDTOMapper;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.domain.exceptions.OrganizerNotFoundException;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.exceptions.UserNotFoundException;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@ExtendWith(MockitoExtension.class)
class OrganizerCommandServiceImplTest {

    @Mock
    private OrganizerRepository organizerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrganizerDTOMapper organizerDTOMapper;

    private OrganizerCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrganizerCommandServiceImpl(
            organizerRepository,
            userRepository,
            organizerDTOMapper
        );
    }

    @Test
    void createOrganizer_WithValidAdminUser_ShouldCreateOrganizer() {
        UUID userId = UUID.randomUUID();
        CreateOrganizerCommand command = new CreateOrganizerCommand(userId);
        User user = mock(User.class);
        Organizer organizer = mock(Organizer.class);
        CreateOrganizerResponse response = mock(CreateOrganizerResponse.class);

        when(user.getRole()).thenReturn(Role.ADMIN);
        when(userRepository.getUserById(any(UserId.class))).thenReturn(Optional.of(user));
        when(organizerRepository.save(any(Organizer.class))).thenReturn(organizer);
        when(organizerDTOMapper.toCreateOrganizerResponse(organizer)).thenReturn(response);

        CreateOrganizerResponse result = service.createOrganizer(command);

        assertNotNull(result);
        verify(organizerRepository).save(any(Organizer.class));
    }

    @Test
    void createOrganizer_WithValidTeacherUser_ShouldCreateOrganizer() {
        UUID userId = UUID.randomUUID();
        CreateOrganizerCommand command = new CreateOrganizerCommand(userId);
        User user = mock(User.class);

        when(user.getRole()).thenReturn(Role.TEACHER);
        when(userRepository.getUserById(any(UserId.class))).thenReturn(Optional.of(user));
        when(organizerRepository.save(any(Organizer.class))).thenReturn(mock(Organizer.class));

        assertDoesNotThrow(() -> service.createOrganizer(command));
    }

    @Test
    void createOrganizer_WithValidStudentOrganizerUser_ShouldCreateOrganizer() {
        UUID userId = UUID.randomUUID();
        CreateOrganizerCommand command = new CreateOrganizerCommand(userId);
        User user = mock(User.class);

        when(user.getRole()).thenReturn(Role.STUDENT_ORGANIZER);
        when(userRepository.getUserById(any(UserId.class))).thenReturn(Optional.of(user));
        when(organizerRepository.save(any(Organizer.class))).thenReturn(mock(Organizer.class));

        assertDoesNotThrow(() -> service.createOrganizer(command));
    }

    @Test
    void createOrganizer_WithNonExistentUser_ShouldThrowUserNotFoundException() {
        UUID userId = UUID.randomUUID();
        CreateOrganizerCommand command = new CreateOrganizerCommand(userId);

        when(userRepository.getUserById(any(UserId.class))).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.createOrganizer(command));
    }

    @Test
    void createOrganizer_WithUnauthorizedRole_ShouldThrowIllegalArgumentException() {
        UUID userId = UUID.randomUUID();
        CreateOrganizerCommand command = new CreateOrganizerCommand(userId);
        User user = mock(User.class);

        when(user.getRole()).thenReturn(Role.STUDENT);
        when(userRepository.getUserById(any(UserId.class))).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () -> service.createOrganizer(command));
    }

    @Test
    void updateOrganizer_WithValidOrganizer_ShouldUpdateOrganizer() {
        UUID organizerId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UpdateOrganizerCommand command = new UpdateOrganizerCommand(organizerId, userId);
        Organizer organizer = mock(Organizer.class);
        UpdateOrganizerResponse response = mock(UpdateOrganizerResponse.class);

        when(organizerRepository.findOrganizerById(any(OrganizerId.class)))
            .thenReturn(Optional.of(organizer));
        when(organizerRepository.save(organizer)).thenReturn(organizer);
        when(organizerDTOMapper.toUpdateOrganizerResponse(organizer)).thenReturn(response);

        UpdateOrganizerResponse result = service.updateOrganizer(command);

        assertNotNull(result);
        verify(organizer).setUserId(any(UserId.class));
        verify(organizerRepository).save(organizer);
    }

    @Test
    void updateOrganizer_WithNonExistentOrganizer_ShouldThrowOrganizerNotFoundException() {
        UUID organizerId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UpdateOrganizerCommand command = new UpdateOrganizerCommand(organizerId, userId);

        when(organizerRepository.findOrganizerById(any(OrganizerId.class)))
            .thenReturn(Optional.empty());

        assertThrows(OrganizerNotFoundException.class, () -> service.updateOrganizer(command));
    }

    @Test
    void deleteOrganizer_WithExistingOrganizer_ShouldDeleteOrganizer() {
        UUID organizerId = UUID.randomUUID();
        DeleteOrganizerCommand command = new DeleteOrganizerCommand(organizerId);

        when(organizerRepository.existsOrganizerById(any(OrganizerId.class))).thenReturn(true);

        assertDoesNotThrow(() -> service.deleteOrganizer(command));
        verify(organizerRepository).delete(any(OrganizerId.class));
    }

    @Test
    void deleteOrganizer_WithNonExistentOrganizer_ShouldThrowOrganizerNotFoundException() {
        UUID organizerId = UUID.randomUUID();
        DeleteOrganizerCommand command = new DeleteOrganizerCommand(organizerId);

        when(organizerRepository.existsOrganizerById(any(OrganizerId.class))).thenReturn(false);

        assertThrows(OrganizerNotFoundException.class, () -> service.deleteOrganizer(command));
        verify(organizerRepository, never()).delete(any(OrganizerId.class));
    }
}
