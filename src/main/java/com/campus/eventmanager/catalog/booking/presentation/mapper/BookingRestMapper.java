package com.campus.eventmanager.catalog.booking.presentation.mapper;

import java.util.UUID;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.DeleteBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.UpdateBookingCommand;
import com.campus.eventmanager.catalog.booking.presentation.dto.CreateBookingRequest;
import com.campus.eventmanager.catalog.booking.presentation.dto.UpdateBookingRequest;

@Mapper(componentModel = "spring")
public interface BookingRestMapper {

    CreateBookingCommand toCommand (CreateBookingRequest request);
    UpdateBookingCommand toCommand (UpdateBookingRequest request);
    
    DeleteBookingCommand toCommand (UUID id);
}
