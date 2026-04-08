package com.campus.eventmanager.catalog.organizer.infrastructure.persistance;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.campus.eventmanager.catalog.organizer.infrastructure.entity.OrganizerEntity;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Repository
public interface JpaOrganizerRepository extends JpaRepository<OrganizerEntity, UUID> {
    Optional<OrganizerEntity> findOrganizerEntityByUserId(UserId userId);

}
