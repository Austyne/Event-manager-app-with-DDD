package com.campus.eventmanager.catalog.organizer.application.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.organizer.application.command.CreateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.DeleteOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.UpdateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.dto.CreateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.UpdateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.mapper.OrganizerDTOMapper;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.application.service.contract.OrganizerCommandService;
import com.campus.eventmanager.catalog.organizer.domain.exceptions.OrganizerNotFoundException;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.exceptions.UserNotFoundException;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Service
public class OrganizerCommandServiceImpl implements OrganizerCommandService {

    private OrganizerRepository organizerRepository;
    private UserRepository userRepository;
    private OrganizerDTOMapper organizerDTOMapper;

    public OrganizerCommandServiceImpl(
            OrganizerRepository organizerRepository,
            UserRepository userRepository,
            OrganizerDTOMapper organizerDTOMapper

    ) {
        this.organizerRepository = organizerRepository;
        this.userRepository = userRepository;
        this.organizerDTOMapper = organizerDTOMapper;
    }

    @Override
    public CreateOrganizerResponse createOrganizer(CreateOrganizerCommand command) {

        UserId userId = new UserId(command.userId());
        User user = userRepository.getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!isAllowedRole(user.getRole())) {
            throw new IllegalArgumentException("User role not authorized.");
        }

        Organizer organizer = new Organizer(userId);

        Organizer savedOrganizer = organizerRepository.save(organizer);
        return organizerDTOMapper.toCreateOrganizerResponse(savedOrganizer);
    }

    private boolean isAllowedRole(Role role) {
        return role == Role.ADMIN ||
                role == Role.TEACHER ||
                role == Role.STUDENT_ORGANIZER;
    }

    @Override
    public UpdateOrganizerResponse updateOrganizer(UpdateOrganizerCommand command) {

        OrganizerId organizerId = new OrganizerId(command.id());

        Organizer organizer = organizerRepository.findOrganizerById(organizerId)
            .orElseThrow(() -> new OrganizerNotFoundException("Organizer does not exist"));

        organizer.setUserId(new UserId(command.userId()));

        Organizer savedOrganizer = organizerRepository.save(organizer);

        return organizerDTOMapper.toUpdateOrganizerResponse(savedOrganizer);
    }

    @Override
    public void deleteOrganizer(DeleteOrganizerCommand command) {
        if (!organizerRepository.existsOrganizerById(new OrganizerId(command.id())))
            throw new OrganizerNotFoundException("Organizer does not exist");

        organizerRepository.delete(new OrganizerId(command.id()));
    }

}
