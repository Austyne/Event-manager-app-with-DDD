package com.campus.eventmanager.catalog.booking.domain.model.valueobj;

import java.util.UUID;

import com.campus.eventmanager.catalog.booking.domain.exceptions.InvalidBookingIdException;

public record BookingId(UUID value) {

    public BookingId {

        if(value == null){
            throw new InvalidBookingIdException("Booking value cannot be null");
        }
    }

    public BookingId() {
        this(UUID.randomUUID());
    }
}
