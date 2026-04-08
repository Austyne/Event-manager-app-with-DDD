package com.campus.eventmanager.catalog.booking.domain.exceptions;

public class BookingNotFoundException extends RuntimeException{
    public BookingNotFoundException (String message){
        super(message);
    }
}
