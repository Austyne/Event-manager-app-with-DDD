package com.campus.eventmanager.catalog.booking.domain.exceptions;

public class InvalidBookingIdException extends RuntimeException{
    public InvalidBookingIdException(String message){
        super(message);
    }
}
