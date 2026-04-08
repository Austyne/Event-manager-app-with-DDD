package com.campus.eventmanager.catalog.organizer.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;

@Repository
public interface OrganizerRepository {

    Optional<Organizer> findOrganizerById(OrganizerId id);

    List<Organizer> findAll();

    boolean existsOrganizerById(OrganizerId organizerId);

    Organizer save(Organizer organizer);

    void delete(OrganizerId id);

    Organizer findOrganizerByUserId(UserId userId);
}
