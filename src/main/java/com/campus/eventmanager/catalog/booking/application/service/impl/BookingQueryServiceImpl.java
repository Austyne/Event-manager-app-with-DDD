package com.campus.eventmanager.catalog.booking.application.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.booking.application.dto.BookingDetailsResponse;
import com.campus.eventmanager.catalog.booking.application.mapper.BookingDTOMapper;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingQueryService;
import com.campus.eventmanager.catalog.booking.domain.exceptions.BookingNotFoundException;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;

import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
@Service
public class BookingQueryServiceImpl implements BookingQueryService{

    private BookingRepository bookingRepository;
    private BookingDTOMapper bookingDTOMapper;
    
    public BookingQueryServiceImpl(
            BookingRepository bookingRepository,
            BookingDTOMapper bookingDTOMapper
    ){
        this.bookingRepository = bookingRepository;
        this.bookingDTOMapper = bookingDTOMapper;
    }

    public BookingDetailsResponse getBookingById(BookingId id){
        Booking booking = bookingRepository.findBookingById(id)
                .orElseThrow(() -> new BookingNotFoundException(""));

        return bookingDTOMapper.toBookingDetailsResponse(booking);
    }

    public List<BookingDetailsResponse> getAllBookings(){
        return bookingRepository.findAll()
                .stream()
                .map(bookingDTOMapper::toBookingDetailsResponse)
                .toList();
    }
}
