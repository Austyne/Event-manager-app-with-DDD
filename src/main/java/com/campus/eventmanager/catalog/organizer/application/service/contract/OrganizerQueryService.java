package com.campus.eventmanager.catalog.organizer.application.service.contract;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.organizer.application.dto.OrganizerDetailsResponse;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;

@Service
public interface OrganizerQueryService {

    public OrganizerDetailsResponse getOrganizerById(OrganizerId id);

    public List<OrganizerDetailsResponse> getAllOrganizers();
}
