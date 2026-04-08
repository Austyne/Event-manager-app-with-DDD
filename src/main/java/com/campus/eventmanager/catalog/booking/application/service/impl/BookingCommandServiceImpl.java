package com.campus.eventmanager.catalog.booking.application.service.impl;

import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomIdException;
import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.DeleteBookingCommand;
import com.campus.eventmanager.catalog.booking.application.command.UpdateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.dto.UpdateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.mapper.BookingDTOMapper;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingCommandService;
import com.campus.eventmanager.catalog.booking.domain.exceptions.BookingNotFoundException;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.EventNotFoundException;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;

import java.time.Instant;

@Service
public class BookingCommandServiceImpl implements BookingCommandService {

    private BookingRepository bookingRepository;
    private EventRepository eventRepository;
    private RoomRepository roomRepository;
    private BookingDTOMapper bookingDTOMapper;
    private CurrentUserProvider currentUserProvider;

    public BookingCommandServiceImpl(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            RoomRepository roomRepository,
            BookingDTOMapper bookingDTOMapper,
            CurrentUserProvider currentUserProvider
    ){
        this.bookingRepository = bookingRepository;
        this.bookingDTOMapper = bookingDTOMapper;
        this.currentUserProvider = currentUserProvider;
        this.roomRepository = roomRepository;
        this.eventRepository = eventRepository;
    }

    private UserId validateCreateAccess() {

        if (currentUserProvider.hasRole(Role.STUDENT)) {
            throw new UnauthorizedActionException("Students cannot book rooms");
        }

        return currentUserProvider.getCurrentUserId();
    }

    private void validateRoomAvailability(
            RoomId id,
            Instant start,
            Instant end
    ) {
        // Check if the start and end date are available for that room
        if (!roomRepository.isRoomAvailable(id, start)) {
            throw new InvalidRoomIdException("Room not available for this start date");
        }

        if (!roomRepository.isRoomAvailable(id, end)) {
            throw new InvalidRoomIdException("Room not available for this end date");
        }
    }
    
    @Override
    public CreateBookingResponse createBooking(CreateBookingCommand command) {
        // validateCreateAccess();

        Room room = roomRepository.getRoomById(new RoomId(command.roomId()))
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));

        validateRoomAvailability(
                room.getId(),
                command.startTime(),
                command.endTime()
        );

        Event event = eventRepository.getEventById(new EventId(command.eventId()))
                .orElseThrow(() -> new EventNotFoundException("event not found"));


        Booking booking = new Booking(
                new EventId(command.eventId()), 
                new RoomId(command.roomId()),
                command.startTime(),
                command.endTime());

        Booking savedBooking = bookingRepository.save(booking);
        return bookingDTOMapper.toCreateBookingResponse(savedBooking);
    }

    @Override
    public UpdateBookingResponse updateBooking(UpdateBookingCommand command) {
        // validateUpdateAccess();
        if(!bookingRepository.existsBookingById(new BookingId(command.id())))
            throw new BookingNotFoundException("Booking does not exist");

        Room room = roomRepository.getRoomById(new RoomId(command.roomId()))
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));

        validateRoomAvailability(
                room.getId(),
                command.startTime(),
                command.endTime()
        );

        Event event = eventRepository.getEventById(new EventId(command.eventId()))
                .orElseThrow(() -> new EventNotFoundException("event not found"));


        Booking booking = new Booking(
                new EventId(command.eventId()), 
                new RoomId(command.roomId()),
                command.startTime(),
                command.endTime());

        booking.setId(new BookingId(command.id()));

        Booking newBooking = bookingRepository.save(booking);
        return bookingDTOMapper.toUpdateBookingResponse(newBooking);
    }

    @Override
    public void deleteBooking(DeleteBookingCommand command) {
        if(!bookingRepository.existsBookingById(new BookingId(command.id())))
            throw new BookingNotFoundException("Booking does not exist");

        bookingRepository.delete(new BookingId(command.id()));
    }

}
