package com.campus.eventmanager.catalog.booking.application.mapper;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.booking.application.dto.BookingDetailsResponse;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.dto.UpdateBookingResponse;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.shared.infrastructure.mapper.ValueObjectMapper;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface BookingDTOMapper {
    
    CreateBookingResponse toCreateBookingResponse(Booking domain);
    UpdateBookingResponse toUpdateBookingResponse(Booking domain);
    BookingDetailsResponse toBookingDetailsResponse(Booking domain);
}
