package com.campus.eventmanager.catalog.organizer.application.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campus.eventmanager.catalog.organizer.application.dto.OrganizerDetailsResponse;
import com.campus.eventmanager.catalog.organizer.application.mapper.OrganizerDTOMapper;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.application.service.contract.OrganizerQueryService;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;

@Transactional(readOnly = true)
@Service
public class OrganizerQueryServiceImpl implements OrganizerQueryService {

    private OrganizerRepository organizerRepository;
    private OrganizerDTOMapper organizerDTOMapper;

    public OrganizerQueryServiceImpl(
            OrganizerRepository organizerRepository,
            OrganizerDTOMapper organizerDTOMapper) {
        this.organizerRepository = organizerRepository;
        this.organizerDTOMapper = organizerDTOMapper;
    }

    public OrganizerDetailsResponse getOrganizerById(OrganizerId id) {
        Organizer organizer = organizerRepository.findOrganizerById(id)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        return organizerDTOMapper.toOrganizerDetailsResponse(organizer);
    }

    public List<OrganizerDetailsResponse> getAllOrganizers() {
        return organizerRepository.findAll()
                .stream()
                .map(organizerDTOMapper::toOrganizerDetailsResponse)
                .toList();
    }
}
