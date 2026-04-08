package com.campus.eventmanager.catalog.booking.application.service.contract;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.DeleteBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.UpdateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.dto.UpdateBookingResponse;

@Service
public interface BookingCommandService {

    CreateBookingResponse createBooking(CreateBookingCommand command);
    UpdateBookingResponse updateBooking(UpdateBookingCommand command);

    void deleteBooking(DeleteBookingCommand command);
}
