package com.campus.eventmanager.catalog.organizer.application.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.campus.eventmanager.catalog.organizer.application.dto.OrganizerDetailsResponse;
import com.campus.eventmanager.catalog.organizer.application.mapper.OrganizerDTOMapper;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;

class OrganizerQueryServiceTest {

    @Mock
    private OrganizerRepository organizerRepository;

    @Mock
    private OrganizerDTOMapper organizerDTOMapper;

    private OrganizerQueryServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new OrganizerQueryServiceImpl(organizerRepository, organizerDTOMapper);
    }

    @Test
    void getOrganizerById_shouldReturnOrganizerDetails_whenOrganizerExists() {
        OrganizerId id = mock(OrganizerId.class);
        Organizer organizer = mock(Organizer.class);
        OrganizerDetailsResponse response = mock(OrganizerDetailsResponse.class);

        when(organizerRepository.findOrganizerById(id))
                .thenReturn(Optional.of(organizer));
        when(organizerDTOMapper.toOrganizerDetailsResponse(organizer))
                .thenReturn(response);

        OrganizerDetailsResponse result = service.getOrganizerById(id);

        assertSame(response, result);
        verify(organizerRepository).findOrganizerById(id);
        verify(organizerDTOMapper).toOrganizerDetailsResponse(organizer);
    }

    @Test
    void getOrganizerById_shouldThrowException_whenOrganizerDoesNotExist() {
        OrganizerId id = mock(OrganizerId.class);

        when(organizerRepository.findOrganizerById(id))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.getOrganizerById(id));

        verify(organizerRepository).findOrganizerById(id);
        verifyNoInteractions(organizerDTOMapper);
    }

    @Test
    void getAllOrganizers_shouldReturnMappedOrganizerList() {
        Organizer organizer1 = mock(Organizer.class);
        Organizer organizer2 = mock(Organizer.class);

        OrganizerDetailsResponse response1 = mock(OrganizerDetailsResponse.class);
        OrganizerDetailsResponse response2 = mock(OrganizerDetailsResponse.class);

        when(organizerRepository.findAll())
                .thenReturn(List.of(organizer1, organizer2));
        when(organizerDTOMapper.toOrganizerDetailsResponse(organizer1))
                .thenReturn(response1);
        when(organizerDTOMapper.toOrganizerDetailsResponse(organizer2))
                .thenReturn(response2);

        List<OrganizerDetailsResponse> result = service.getAllOrganizers();

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(response1, response2)));

        verify(organizerRepository).findAll();
        verify(organizerDTOMapper).toOrganizerDetailsResponse(organizer1);
        verify(organizerDTOMapper).toOrganizerDetailsResponse(organizer2);
    }
}

