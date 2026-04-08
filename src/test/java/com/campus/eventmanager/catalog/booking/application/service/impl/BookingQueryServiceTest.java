package com.campus.eventmanager.catalog.booking.application.service.impl;

import com.campus.eventmanager.catalog.booking.application.dto.BookingDetailsResponse;
import com.campus.eventmanager.catalog.booking.application.mapper.BookingDTOMapper;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingQueryService;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingQueryServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BookingDTOMapper bookingDTOMapper;

    private BookingQueryService service;

    private static final UUID BOOKING_ID = UUID.randomUUID();
    private static final UUID EVENT_ID = UUID.randomUUID();
    private static final UUID ROOM_ID = UUID.randomUUID();
    private static final Instant START_TIME = Instant.now().plus(1, ChronoUnit.HOURS);
    private static final Instant END_TIME = START_TIME.plus(1, ChronoUnit.HOURS);

    @BeforeEach
    void setUp() {
        service = new BookingQueryServiceImpl(bookingRepository, bookingDTOMapper);
    }

    @Test
    void getBookingById_withExistingBooking_returnsBookingDetails() {
        BookingId bookingId = new BookingId(BOOKING_ID);
        Booking booking = new Booking(
            new EventId(EVENT_ID), 
            new RoomId(ROOM_ID), 
            START_TIME, 
            END_TIME
        );
        BookingDetailsResponse expectedResponse = mock(BookingDetailsResponse.class);

        when(bookingRepository.findBookingById(bookingId)).thenReturn(Optional.of(booking));
        when(bookingDTOMapper.toBookingDetailsResponse(booking)).thenReturn(expectedResponse);

        BookingDetailsResponse result = service.getBookingById(bookingId);

        assertEquals(expectedResponse, result);
        verify(bookingRepository).findBookingById(bookingId);
        verify(bookingDTOMapper).toBookingDetailsResponse(booking);
    }

    @Test
    void getAllBookings_withMultipleBookings_returnsAllBookings() {
        Booking booking1 = new Booking(
            new EventId(EVENT_ID), 
            new RoomId(ROOM_ID), 
            START_TIME, 
            END_TIME
        );
        Booking booking2 = new Booking(
            new EventId(), 
            new RoomId(), 
            START_TIME.plus(2, ChronoUnit.HOURS), 
            END_TIME.plus(2, ChronoUnit.HOURS)
        );
        List<Booking> bookings = Arrays.asList(booking1, booking2);
        
        BookingDetailsResponse response1 = mock(BookingDetailsResponse.class);
        BookingDetailsResponse response2 = mock(BookingDetailsResponse.class);

        when(bookingRepository.findAll()).thenReturn(bookings);
        when(bookingDTOMapper.toBookingDetailsResponse(any(Booking.class)))
            .thenReturn(response1, response2);

        List<BookingDetailsResponse> result = service.getAllBookings();

        assertEquals(2, result.size());
        assertEquals(response1, result.get(0));
        assertEquals(response2, result.get(1));
        verify(bookingRepository).findAll();
        verify(bookingDTOMapper, times(2)).toBookingDetailsResponse(any(Booking.class));
    }

    @Test
    void getAllBookings_withNoBookings_returnsEmptyList() {
        when(bookingRepository.findAll()).thenReturn(List.of());

        List<BookingDetailsResponse> result = service.getAllBookings();

        assertTrue(result.isEmpty());
        verify(bookingRepository).findAll();
        verify(bookingDTOMapper, never()).toBookingDetailsResponse(any());
    }
}
