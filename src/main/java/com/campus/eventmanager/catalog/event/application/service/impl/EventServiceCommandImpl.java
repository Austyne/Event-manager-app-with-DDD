package com.campus.eventmanager.catalog.event.application.service.impl;

import com.campus.eventmanager.catalog.event.domain.events.EventUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.extern.slf4j.Slf4j;


import java.util.ArrayList;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.attendee.application.repository.AttendeeRepository;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingCommandService;
import com.campus.eventmanager.catalog.event.application.commands.AddAttendeeCommand;
import com.campus.eventmanager.catalog.event.application.commands.CreateEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.UpdateEventCommand;
import com.campus.eventmanager.catalog.event.application.dto.CreateEventResponse;
import com.campus.eventmanager.catalog.event.application.dto.UpdateEventResponse;
import com.campus.eventmanager.catalog.event.application.mapper.EventDTOMapper;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.application.service.contract.EventCommandService;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import java.time.ZoneId;

@Slf4j
@Transactional
@Service
public class EventServiceCommandImpl implements EventCommandService {
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final EventDTOMapper eventDTOMapper;
    private final CurrentUserProvider currentUserProvider;
    private final AttendeeRepository attendeeRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final BookingCommandService bookingService;
    private final OrganizerRepository organizerRepository;

    public EventServiceCommandImpl(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            EventDTOMapper eventDTOMapper,
            CurrentUserProvider currentUserProvider,
            AttendeeRepository attendeeRepository,
            UserRepository userRepository,
            ApplicationEventPublisher eventPublisher,
            BookingCommandService bookingService,
            OrganizerRepository organizerRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.eventDTOMapper = eventDTOMapper;
        this.currentUserProvider = currentUserProvider;
        this.attendeeRepository = attendeeRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
        this.bookingService = bookingService;
        this.organizerRepository = organizerRepository;
    }

    private UserId validateCreateAccess() {
        log.info("Validating user roles");
        if (currentUserProvider.hasRole(Role.STUDENT)) {
            throw new UnauthorizedActionException("Students cannot create events");
        }

        log.info("User validated");
        return currentUserProvider.getCurrentUserId();
    }

    private void checkUniqueEventName(EventName name) {
        if (eventRepository.existsEventByName(name.value())) {
            throw new IllegalArgumentException("Event name already in use");
        }
    }

    @Override
    public CreateEventResponse createEvent(CreateEventCommand command) {
        validateCreateAccess();
        checkUniqueEventName(command.name());

        Event event = new Event(
                command.startDateTime(),
                command.endDateTime(),
                command.capacity(),
                command.room(),
                command.name());

        Event savedEvent = eventRepository.save(event);

        CreateBookingCommand bookingCommand = new CreateBookingCommand(
                command.room().getId().value(),
                savedEvent.getId().value(),
                command.startDateTime().atZone(ZoneId.systemDefault()).toInstant(),
                command.endDateTime().atZone(ZoneId.systemDefault()).toInstant());

        CreateBookingResponse bookingResponse = bookingService.createBooking(bookingCommand);
        
        UserId currentUserId = currentUserProvider.getCurrentUserId();
        Optional<User> currentUser = userRepository.getUserById(currentUserId);
        Organizer organizer = organizerRepository.findOrganizerByUserId(currentUserId);
        if(organizer == null) {
            organizer = new Organizer(currentUser.get().getUserId());
            organizerRepository.save(organizer);
        }
        savedEvent.setOrganizer(organizer);
        organizerRepository.save(organizer);

        Booking savedBooking = bookingRepository.findBookingById(bookingResponse.id())
                .orElseThrow(() -> new IllegalStateException("Booking not found after creation"));
        savedEvent.setBooking(savedBooking);

        return eventDTOMapper.toCreateResponse(savedEvent);
    }

    @Override
    public UpdateEventResponse updateEvent(UpdateEventCommand command) {
        validateCreateAccess();

        EventId eventId = new EventId(command.eventId());
        Event event = eventRepository.getEventById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (!event.getName().equals(command.name())) {
            checkUniqueEventName(command.name());
        }

        event.setOrganizer(command.organizer());
        event.setStartDateTime(command.startDateTime());
        event.setEndDateTime(command.endDateTime());
        event.setCapacity(command.capacity());
        event.setRoom(command.room());
        event.setName(command.name());

        Event updatedEvent = eventRepository.save(event);

        if (event.getBooking() != null && event.getBooking().getId() != null) {
            Booking existingBooking = bookingRepository.findBookingById(event.getBooking().getId())
                    .orElse(null);
            if (existingBooking != null) {
                existingBooking.setRoomId(new RoomId(command.room().getId().value()));
                existingBooking.setStartTime(command.startDateTime().atZone(ZoneId.systemDefault()).toInstant());
                existingBooking.setEndTime(command.endDateTime().atZone(ZoneId.systemDefault()).toInstant());
                bookingRepository.save(existingBooking);
            }
        }

        eventPublisher.publishEvent(new EventUpdatedEvent(this, updatedEvent));

        return eventDTOMapper.toUpdateResponse(updatedEvent);
    }

    @Override
    public void deleteEvent(DeleteEventCommand command) {
        validateCreateAccess();

        Event event = eventRepository.getEventById(command.eventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (event.getBooking() != null && event.getBooking().getId() != null) {
            bookingRepository.delete(event.getBooking().getId());
        }

        eventRepository.delete(event.getId());
    }

    @Override
    public String addAttendee(AddAttendeeCommand command) {

        Event event = eventRepository.getEventById(command.eventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        UserId currentUserId = currentUserProvider.getCurrentUserId();
        Optional<User> currentUser = userRepository.getUserById(currentUserId);
        OrganizerId organizerId = event.getOrganizer().getId();

        if (event.getCapacity() <= event.getAttendees().size()) {
            event.getWaitlistedUsers().add(currentUser.get());
            return "Event capacity reached and user has been added to the waitlist";
        }

        Attendee existingAttendee = attendeeRepository.findAttendeeByUserId(currentUserId);

        if(existingAttendee != null && !event.getAttendees().contains(existingAttendee)) {
            event.getAttendees().add(existingAttendee);
        }
        else if (existingAttendee == null) {
            Attendee newAttendee = new Attendee(currentUser.get().getUserId(), organizerId);
            event.getAttendees().add(newAttendee);
            attendeeRepository.save(newAttendee);
        }
        eventRepository.save(event);

        return "User successfully added as an attendee";

    }

}
