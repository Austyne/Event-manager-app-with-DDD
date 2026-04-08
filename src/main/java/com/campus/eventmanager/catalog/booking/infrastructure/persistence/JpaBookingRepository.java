package com.campus.eventmanager.catalog.booking.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.campus.eventmanager.catalog.booking.infrastructure.entity.BookingEntity;

@Repository
public interface JpaBookingRepository extends JpaRepository<BookingEntity, UUID> {

}
