package com.campus.eventmanager.catalog.attendee.infrastructure.persistence;

import com.campus.eventmanager.catalog.attendee.infrastructure.entity.AttendeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaAttendeeRepository extends JpaRepository<AttendeeEntity, UUID> {
    Optional<AttendeeEntity> findAttendeeByUserId(UUID userId);
}
