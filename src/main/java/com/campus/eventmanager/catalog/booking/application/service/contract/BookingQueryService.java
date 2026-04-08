package com.campus.eventmanager.catalog.booking.application.service.contract;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.booking.application.dto.BookingDetailsResponse;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;

@Service
public interface BookingQueryService {

    public BookingDetailsResponse getBookingById(BookingId id);
    public List<BookingDetailsResponse> getAllBookings();

}
