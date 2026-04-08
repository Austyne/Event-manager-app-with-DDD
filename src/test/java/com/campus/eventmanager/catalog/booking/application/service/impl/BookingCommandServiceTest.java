package com.campus.eventmanager.catalog.booking.application.service.impl;

import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.DeleteBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.UpdateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.dto.UpdateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.mapper.BookingDTOMapper;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingCommandService;
import com.campus.eventmanager.catalog.booking.application.service.impl.BookingCommandServiceImpl;
import com.campus.eventmanager.catalog.booking.domain.exceptions.BookingNotFoundException;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.EventNotFoundException;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomIdException;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingCommandServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private BookingDTOMapper bookingDTOMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private BookingCommandService service;

    private static final UUID BOOKING_ID = UUID.randomUUID();
    private static final UUID EVENT_ID = UUID.randomUUID();
    private static final UUID ROOM_ID = UUID.randomUUID();
    private static final Instant START_TIME = Instant.now().plus(1, ChronoUnit.HOURS);
    private static final Instant END_TIME = START_TIME.plus(1, ChronoUnit.HOURS);

    @BeforeEach
    void setUp() {
        service = new BookingCommandServiceImpl(
            bookingRepository,
            eventRepository,
            roomRepository,
            bookingDTOMapper,
            currentUserProvider
        );
    }

    @Test
    void createBooking_withValidData_createsBooking() {
        CreateBookingCommand command = new CreateBookingCommand(EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);
        Event event = mock(Event.class);
        Booking booking = new Booking(new EventId(EVENT_ID), new RoomId(ROOM_ID), START_TIME, END_TIME);
        CreateBookingResponse expectedResponse = mock(CreateBookingResponse.class);

        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), any(Instant.class))).thenReturn(true);
        when(eventRepository.getEventById(any(EventId.class))).thenReturn(Optional.of(event));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingDTOMapper.toCreateBookingResponse(booking)).thenReturn(expectedResponse);

        CreateBookingResponse result = service.createBooking(command);

        assertEquals(expectedResponse, result);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void createBooking_withNonExistentRoom_throwsRoomNotFoundException() {
        CreateBookingCommand command = new CreateBookingCommand(EVENT_ID, ROOM_ID, START_TIME, END_TIME);

        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.empty());

        assertThrows(RoomNotFoundException.class, () -> service.createBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_withNonExistentEvent_throwsEventNotFoundException() {
        CreateBookingCommand command = new CreateBookingCommand(EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);

        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), any(Instant.class))).thenReturn(true);
        when(eventRepository.getEventById(any(EventId.class))).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> service.createBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_whenRoomNotAvailableAtStart_throwsInvalidRoomIdException() {
        CreateBookingCommand command = new CreateBookingCommand(EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);

        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), eq(START_TIME))).thenReturn(false);

        assertThrows(InvalidRoomIdException.class, () -> service.createBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_whenRoomNotAvailableAtEnd_throwsInvalidRoomIdException() {
        CreateBookingCommand command = new CreateBookingCommand(EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);

        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), eq(START_TIME))).thenReturn(true);
        when(roomRepository.isRoomAvailable(any(RoomId.class), eq(END_TIME))).thenReturn(false);

        assertThrows(InvalidRoomIdException.class, () -> service.createBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void updateBooking_withValidData_updatesBooking() {
        UpdateBookingCommand command = new UpdateBookingCommand(BOOKING_ID, EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);
        Event event = mock(Event.class);
        Booking booking = new Booking(new EventId(EVENT_ID), new RoomId(ROOM_ID), START_TIME, END_TIME);
        booking.setId(new BookingId(BOOKING_ID));
        UpdateBookingResponse expectedResponse = mock(UpdateBookingResponse.class);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(true);
        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), any(Instant.class))).thenReturn(true);
        when(eventRepository.getEventById(any(EventId.class))).thenReturn(Optional.of(event));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(bookingDTOMapper.toUpdateBookingResponse(booking)).thenReturn(expectedResponse);

        UpdateBookingResponse result = service.updateBooking(command);

        assertEquals(expectedResponse, result);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void updateBooking_withNonExistentBooking_throwsBookingNotFoundException() {
        UpdateBookingCommand command = new UpdateBookingCommand(BOOKING_ID, EVENT_ID, ROOM_ID, START_TIME, END_TIME);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(false);

        assertThrows(BookingNotFoundException.class, () -> service.updateBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void updateBooking_withNonExistentRoom_throwsRoomNotFoundException() {
        UpdateBookingCommand command = new UpdateBookingCommand(BOOKING_ID, EVENT_ID, ROOM_ID, START_TIME, END_TIME);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(true);
        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.empty());

        assertThrows(RoomNotFoundException.class, () -> service.updateBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void updateBooking_withNonExistentEvent_throwsEventNotFoundException() {
        UpdateBookingCommand command = new UpdateBookingCommand(BOOKING_ID, EVENT_ID, ROOM_ID, START_TIME, END_TIME);
        Room room = mock(Room.class);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(true);
        when(roomRepository.getRoomById(any(RoomId.class))).thenReturn(Optional.of(room));
        when(room.getId()).thenReturn(new RoomId(ROOM_ID));
        when(roomRepository.isRoomAvailable(any(RoomId.class), any(Instant.class))).thenReturn(true);
        when(eventRepository.getEventById(any(EventId.class))).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> service.updateBooking(command));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void deleteBooking_withExistingBooking_deletesBooking() {
        DeleteBookingCommand command = new DeleteBookingCommand(BOOKING_ID);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(true);

        service.deleteBooking(command);

        verify(bookingRepository).delete(any(BookingId.class));
    }

    @Test
    void deleteBooking_withNonExistentBooking_throwsBookingNotFoundException() {
        DeleteBookingCommand command = new DeleteBookingCommand(BOOKING_ID);

        when(bookingRepository.existsBookingById(any(BookingId.class))).thenReturn(false);

        assertThrows(BookingNotFoundException.class, () -> service.deleteBooking(command));
        verify(bookingRepository, never()).delete(any());
    }
}
