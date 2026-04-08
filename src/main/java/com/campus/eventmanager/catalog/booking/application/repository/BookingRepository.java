package com.campus.eventmanager.catalog.booking.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;

@Repository
public interface BookingRepository {

    Optional<Booking> findBookingById(BookingId id);

    List<Booking> findAll();

    boolean existsBookingById(BookingId bookingId);

    Booking save(Booking booking);

    void delete(BookingId id);
}
