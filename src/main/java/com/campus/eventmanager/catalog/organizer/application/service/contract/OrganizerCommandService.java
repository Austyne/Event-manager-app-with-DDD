package com.campus.eventmanager.catalog.organizer.application.service.contract;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.organizer.application.command.CreateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.DeleteOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.UpdateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.dto.CreateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.UpdateOrganizerResponse;

@Service
public interface OrganizerCommandService {

    CreateOrganizerResponse createOrganizer(CreateOrganizerCommand command);

    UpdateOrganizerResponse updateOrganizer(UpdateOrganizerCommand command);

    void deleteOrganizer(DeleteOrganizerCommand command);
}
