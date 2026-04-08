package com.campus.eventmanager.catalog.organizer.presentation.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campus.eventmanager.catalog.organizer.application.command.CreateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.DeleteOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.command.UpdateOrganizerCommand;
import com.campus.eventmanager.catalog.organizer.application.dto.CreateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.OrganizerDetailsResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.UpdateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.service.contract.OrganizerCommandService;
import com.campus.eventmanager.catalog.organizer.application.service.contract.OrganizerQueryService;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.organizer.presentation.dto.CreateOrganizerRequest;
import com.campus.eventmanager.catalog.organizer.presentation.dto.UpdateOrganizerRequest;
import com.campus.eventmanager.catalog.organizer.presentation.mapper.OrganizerRestMapper;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RequestMapping("/api/organizers")
@RestController
public class OrganizerController {

    private final OrganizerCommandService organizerCommandService;
    private final OrganizerQueryService organizerQueryService;
    private final OrganizerRestMapper organizerRestMapper;

    public OrganizerController(
            OrganizerCommandService organizerCommandService,
            OrganizerQueryService organizerQueryService,
            OrganizerRestMapper organizerRestMapper) {
        this.organizerCommandService = organizerCommandService;
        this.organizerQueryService = organizerQueryService;
        this.organizerRestMapper = organizerRestMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizerDetailsResponse> getOrganizerById(@PathVariable UUID id) {

        OrganizerDetailsResponse response = organizerQueryService.getOrganizerById(new OrganizerId(id));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrganizerDetailsResponse>> getAllOrganizers() {

        List<OrganizerDetailsResponse> response = organizerQueryService.getAllOrganizers();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping
    public ResponseEntity<CreateOrganizerResponse> createOrganizer(
            @RequestBody CreateOrganizerRequest request) {
        CreateOrganizerCommand command = organizerRestMapper
                .toCommand(request);

        CreateOrganizerResponse response = organizerCommandService
                .createOrganizer(command);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping
    public ResponseEntity<UpdateOrganizerResponse> updateOrganizer(
            @RequestBody UpdateOrganizerRequest request) {
            UpdateOrganizerCommand command = organizerRestMapper
                .toCommand(request);

            UpdateOrganizerResponse response = organizerCommandService
                .updateOrganizer(command);

            return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
            }


    @DeleteMapping("/{id}")
    public void deleteOrganizer(@PathVariable UUID id) {
        DeleteOrganizerCommand command = organizerRestMapper.toCommand(id);
        organizerCommandService.deleteOrganizer(command);
    }

}
