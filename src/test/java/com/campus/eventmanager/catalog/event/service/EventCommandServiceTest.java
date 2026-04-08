package com.campus.eventmanager.catalog.event.service;

import com.campus.eventmanager.catalog.attendee.application.repository.AttendeeRepository;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.booking.application.command.CreateBookingCommand;
import com.campus.eventmanager.catalog.booking.application.dto.CreateBookingResponse;
import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.application.service.contract.BookingCommandService;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.application.commands.AddAttendeeCommand;
import com.campus.eventmanager.catalog.event.application.commands.CreateEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.commands.UpdateEventCommand;
import com.campus.eventmanager.catalog.event.application.dto.CreateEventResponse;
import com.campus.eventmanager.catalog.event.application.dto.UpdateEventResponse;
import com.campus.eventmanager.catalog.event.application.mapper.EventDTOMapper;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.application.service.impl.EventServiceCommandImpl;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventCommandService Tests")
class EventCommandServiceTest {

    @Mock
    private EventRepository eventRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private EventDTOMapper eventDTOMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @Mock
    private AttendeeRepository attendeeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingCommandService bookingService;
    @Mock
    private OrganizerRepository organizerRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private EventServiceCommandImpl eventCommandService;

    private UserId userId;
    private User user;
    private EventId eventId;
    private Event event;
    private Room room;
    private EventName eventName;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Organizer organizer;
    private OrganizerId organizerId;

    @BeforeEach
    void setUp() {
        userId = new UserId(UUID.randomUUID());
        user = new User(
                userId,
                "John Doe",
                new Email("john.doe@example.com"),
                "password123",
                Role.TEACHER,
                UserAccountStatus.ACTIVE);

        eventId = new EventId(UUID.randomUUID());
        startDateTime = LocalDateTime.of(2025, 12, 20, 10, 0);
        endDateTime = LocalDateTime.of(2025, 12, 20, 12, 0);
        eventName = new EventName("Tech Conference 2025");
        room = new Room(new RoomName("Conference Hall A"), 100, userId);
        room.setId(new RoomId(UUID.randomUUID()));

        organizerId = new OrganizerId(UUID.randomUUID());
        organizer = new Organizer(userId);
        organizer.setId(organizerId);

        event = new Event(startDateTime, endDateTime, 50, room, eventName);
        event.setId(eventId);
        event.setOrganizer(organizer);
    }

    @Nested
    @DisplayName("createEvent Tests")
    class CreateEventTests {

        private CreateEventCommand createCommand;

        @BeforeEach
        void setUp() {
            createCommand = new CreateEventCommand(
                    startDateTime,
                    endDateTime,
                    50,
                    room,
                    eventName);
        }

        @Test
        @DisplayName("Should create event successfully when user is LECTURER")
        void shouldCreateEventSuccessfullyForLecturer() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.existsEventByName(eventName.value())).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            BookingId bookingId = new BookingId(UUID.randomUUID());
            CreateBookingResponse bookingResponse = new CreateBookingResponse(
                    bookingId,
                    event.getId().value(),
                    room.getId().value(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            given(bookingService.createBooking(any(CreateBookingCommand.class))).willReturn(bookingResponse);

            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.of(booking));

            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(organizerRepository.findOrganizerByUserId(userId)).willReturn(organizer);
            given(organizerRepository.save(any(Organizer.class))).willReturn(organizer);

            CreateEventResponse expectedResponse = mock(CreateEventResponse.class);
            given(eventDTOMapper.toCreateResponse(any(Event.class))).willReturn(expectedResponse);

            // Act
            CreateEventResponse result = eventCommandService.createEvent(createCommand);

            // Assert
            assertThat(result).isEqualTo(expectedResponse);
            verify(eventRepository).save(any(Event.class));
            verify(bookingService).createBooking(any(CreateBookingCommand.class));
            verify(organizerRepository).save(organizer);
        }

        @Test
        @DisplayName("Should create organizer when user has no organizer profile")
        void shouldCreateOrganizerWhenNotExists() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.existsEventByName(eventName.value())).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            BookingId bookingId = new BookingId(UUID.randomUUID());
            CreateBookingResponse bookingResponse = new CreateBookingResponse(
                    bookingId,
                    event.getId().value(),
                    room.getId().value(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            given(bookingService.createBooking(any(CreateBookingCommand.class))).willReturn(bookingResponse);

            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.of(booking));

            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(organizerRepository.findOrganizerByUserId(userId)).willReturn(null);
            given(organizerRepository.save(any(Organizer.class))).willReturn(organizer);

            CreateEventResponse expectedResponse = mock(CreateEventResponse.class);
            given(eventDTOMapper.toCreateResponse(any(Event.class))).willReturn(expectedResponse);

            // Act
            eventCommandService.createEvent(createCommand);

            // Assert
            verify(organizerRepository, times(2)).save(any(Organizer.class));
        }

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is STUDENT")
        void shouldThrowExceptionForStudent() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.createEvent(createCommand))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Students cannot create events");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when event name already exists")
        void shouldThrowExceptionWhenNameExists() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.existsEventByName(eventName.value())).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.createEvent(createCommand))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event name already in use");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create booking with correct parameters")
        void shouldCreateBookingWithCorrectParameters() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.existsEventByName(eventName.value())).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            BookingId bookingId = new BookingId(UUID.randomUUID());
            CreateBookingResponse bookingResponse = new CreateBookingResponse(
                    bookingId,
                    event.getId().value(),
                    room.getId().value(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            given(bookingService.createBooking(any(CreateBookingCommand.class))).willReturn(bookingResponse);

            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.of(booking));

            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(organizerRepository.findOrganizerByUserId(userId)).willReturn(organizer);
            given(organizerRepository.save(any(Organizer.class))).willReturn(organizer);
            given(eventDTOMapper.toCreateResponse(any(Event.class))).willReturn(mock(CreateEventResponse.class));

            // Act
            eventCommandService.createEvent(createCommand);

            // Assert
            ArgumentCaptor<CreateBookingCommand> captor = ArgumentCaptor.forClass(CreateBookingCommand.class);
            verify(bookingService).createBooking(captor.capture());

            CreateBookingCommand capturedCommand = captor.getValue();
            assertThat(capturedCommand.roomId()).isEqualTo(room.getId().value());
            assertThat(capturedCommand.eventId()).isEqualTo(event.getId().value());
        }

        @Test
        @DisplayName("Should throw exception when booking not found after creation")
        void shouldThrowExceptionWhenBookingNotFoundAfterCreation() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.existsEventByName(eventName.value())).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            BookingId bookingId = new BookingId(UUID.randomUUID());
            CreateBookingResponse bookingResponse = new CreateBookingResponse(
                    bookingId,
                    event.getId().value(),
                    room.getId().value(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            given(bookingService.createBooking(any(CreateBookingCommand.class))).willReturn(bookingResponse);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.empty());

            // Need to mock these to avoid NoSuchElementException before reaching the
            // booking check
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(organizerRepository.findOrganizerByUserId(userId)).willReturn(organizer);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.createEvent(createCommand))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Booking not found after creation");
        }
    }

    @Nested
    @DisplayName("updateEvent Tests")
    class UpdateEventTests {

        private UpdateEventCommand updateCommand;

        @BeforeEach
        void setUp() {
            updateCommand = new UpdateEventCommand(
                    eventId.value(),
                    organizer,
                    startDateTime.plusHours(1),
                    endDateTime.plusHours(1),
                    60,
                    room,
                    new EventName("Updated Conference"));
        }

        @Test
        @DisplayName("Should update event successfully")
        void shouldUpdateEventSuccessfully() {
            // Arrange
            BookingId bookingId = new BookingId(UUID.randomUUID());
            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            event.setBooking(booking);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventRepository.existsEventByName("Updated Conference")).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.of(booking));
            given(bookingRepository.save(any(Booking.class))).willReturn(booking);

            UpdateEventResponse expectedResponse = mock(UpdateEventResponse.class);
            given(eventDTOMapper.toUpdateResponse(any(Event.class))).willReturn(expectedResponse);

            // Act
            UpdateEventResponse result = eventCommandService.updateEvent(updateCommand);

            // Assert
            assertThat(result).isEqualTo(expectedResponse);
            verify(eventRepository).save(any(Event.class));
            verify(bookingRepository).save(any(Booking.class));
        }

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is STUDENT")
        void shouldThrowExceptionForStudent() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.updateEvent(updateCommand))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Students cannot create events");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when event not found")
        void shouldThrowExceptionWhenEventNotFound() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.updateEvent(updateCommand))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event not found");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when new name already exists")
        void shouldThrowExceptionWhenNewNameExists() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventRepository.existsEventByName("Updated Conference")).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.updateEvent(updateCommand))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event name already in use");

            verify(eventRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should allow update with same name")
        void shouldAllowUpdateWithSameName() {
            // Arrange
            UpdateEventCommand sameNameCommand = new UpdateEventCommand(
                    eventId.value(),
                    organizer,
                    startDateTime.plusHours(1),
                    endDateTime.plusHours(1),
                    60,
                    room,
                    eventName // Same name
            );

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventRepository.save(any(Event.class))).willReturn(event);

            UpdateEventResponse expectedResponse = mock(UpdateEventResponse.class);
            given(eventDTOMapper.toUpdateResponse(any(Event.class))).willReturn(expectedResponse);

            // Act
            UpdateEventResponse result = eventCommandService.updateEvent(sameNameCommand);

            // Assert
            assertThat(result).isEqualTo(expectedResponse);
            verify(eventRepository, never()).existsEventByName(anyString());
        }

        @Test
        @DisplayName("Should update booking when event has booking")
        void shouldUpdateBookingWhenEventHasBooking() {
            // Arrange
            BookingId bookingId = new BookingId(UUID.randomUUID());
            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            event.setBooking(booking);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventRepository.existsEventByName("Updated Conference")).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);
            given(bookingRepository.findBookingById(bookingId)).willReturn(Optional.of(booking));
            given(bookingRepository.save(any(Booking.class))).willReturn(booking);
            given(eventDTOMapper.toUpdateResponse(any(Event.class))).willReturn(mock(UpdateEventResponse.class));

            // Act
            eventCommandService.updateEvent(updateCommand);

            // Assert
            verify(bookingRepository).save(any(Booking.class));
        }

        @Test
        @DisplayName("Should not update booking when event has no booking")
        void shouldNotUpdateBookingWhenEventHasNoBooking() {
            // Arrange
            event.setBooking(null);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventRepository.existsEventByName("Updated Conference")).willReturn(false);
            given(eventRepository.save(any(Event.class))).willReturn(event);
            given(eventDTOMapper.toUpdateResponse(any(Event.class))).willReturn(mock(UpdateEventResponse.class));

            // Act
            eventCommandService.updateEvent(updateCommand);

            // Assert
            verify(bookingRepository, never()).findBookingById(any());
            verify(bookingRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteEvent Tests")
    class DeleteEventTests {

        private DeleteEventCommand deleteCommand;

        @BeforeEach
        void setUp() {
            deleteCommand = new DeleteEventCommand(eventId);
        }

        @Test
        @DisplayName("Should delete event successfully")
        void shouldDeleteEventSuccessfully() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));

            // Act
            eventCommandService.deleteEvent(deleteCommand);

            // Assert
            verify(eventRepository).delete(eventId);
        }

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is STUDENT")
        void shouldThrowExceptionForStudent() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.deleteEvent(deleteCommand))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Students cannot create events");

            verify(eventRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should throw exception when event not found")
        void shouldThrowExceptionWhenEventNotFound() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.deleteEvent(deleteCommand))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event not found");

            verify(eventRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should delete booking when event has booking")
        void shouldDeleteBookingWhenEventHasBooking() {
            // Arrange
            BookingId bookingId = new BookingId(UUID.randomUUID());
            Booking booking = new Booking(eventId, room.getId(),
                    startDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                    endDateTime.atZone(ZoneId.systemDefault()).toInstant());
            booking.setId(bookingId);
            event.setBooking(booking);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));

            // Act
            eventCommandService.deleteEvent(deleteCommand);

            // Assert
            verify(bookingRepository).delete(bookingId);
            verify(eventRepository).delete(eventId);
        }

        @Test
        @DisplayName("Should not delete booking when event has no booking")
        void shouldNotDeleteBookingWhenEventHasNoBooking() {
            // Arrange
            event.setBooking(null);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));

            // Act
            eventCommandService.deleteEvent(deleteCommand);

            // Assert
            verify(bookingRepository, never()).delete(any());
            verify(eventRepository).delete(eventId);
        }
    }

    @Nested
    @DisplayName("addAttendee Tests")
    class AddAttendeeTests {

        private AddAttendeeCommand addAttendeeCommand;

        @BeforeEach
        void setUp() {
            addAttendeeCommand = new AddAttendeeCommand(eventId);
            event.setAttendees(new HashSet<>());
            event.setWaitlistedUsers(new ArrayList<>());
        }

        @Test
        @DisplayName("Should add new attendee successfully when capacity available")
        void shouldAddNewAttendeeSuccessfully() {
            // Arrange
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(attendeeRepository.findAttendeeByUserId(userId)).willReturn(null);
            given(attendeeRepository.save(any(Attendee.class))).willReturn(new Attendee(userId, organizerId));
            given(eventRepository.save(any(Event.class))).willReturn(event);

            // Act
            String result = eventCommandService.addAttendee(addAttendeeCommand);

            // Assert
            assertThat(result).isEqualTo("User successfully added as an attendee");
            verify(attendeeRepository).save(any(Attendee.class));
            verify(eventRepository).save(event);
        }

        @Test
        @DisplayName("Should add existing attendee to event")
        void shouldAddExistingAttendeeToEvent() {
            // Arrange
            Attendee existingAttendee = new Attendee(userId, organizerId);

            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(attendeeRepository.findAttendeeByUserId(userId)).willReturn(existingAttendee);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            // Act
            String result = eventCommandService.addAttendee(addAttendeeCommand);

            // Assert
            assertThat(result).isEqualTo("User successfully added as an attendee");
            assertThat(event.getAttendees()).contains(existingAttendee);
            verify(attendeeRepository, never()).save(any());
            verify(eventRepository).save(event);
        }

        @Test
        @DisplayName("Should add user to waitlist when capacity reached")
        void shouldAddUserToWaitlistWhenCapacityReached() {
            // Arrange
            event.setCapacity(1);
            Attendee attendee1 = new Attendee(new UserId(UUID.randomUUID()), organizerId);
            event.getAttendees().add(attendee1);

            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));

            // Act
            String result = eventCommandService.addAttendee(addAttendeeCommand);

            // Assert
            assertThat(result).isEqualTo("Event capacity reached and user has been added to the waitlist");
            assertThat(event.getWaitlistedUsers()).contains(user);
            verify(attendeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when event not found")
        void shouldThrowExceptionWhenEventNotFound() {
            // Arrange
            given(eventRepository.getEventById(eventId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> eventCommandService.addAttendee(addAttendeeCommand))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event not found");

            verify(attendeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should not add attendee if already in event")
        void shouldNotAddAttendeeIfAlreadyInEvent() {
            // Arrange
            Attendee existingAttendee = new Attendee(userId, organizerId);
            event.getAttendees().add(existingAttendee);

            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));
            given(attendeeRepository.findAttendeeByUserId(userId)).willReturn(existingAttendee);
            given(eventRepository.save(any(Event.class))).willReturn(event);

            // Act
            String result = eventCommandService.addAttendee(addAttendeeCommand);

            // Assert
            assertThat(result).isEqualTo("User successfully added as an attendee");
            verify(attendeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should add user to waitlist when capacity exactly equals attendees")
        void shouldAddToWaitlistWhenCapacityEqualsAttendees() {
            // Arrange
            event.setCapacity(1);
            Attendee attendee1 = new Attendee(new UserId(UUID.randomUUID()), organizerId);
            event.getAttendees().add(attendee1);

            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(currentUserProvider.getCurrentUserId()).willReturn(userId);
            given(userRepository.getUserById(userId)).willReturn(Optional.of(user));

            // Act
            String result = eventCommandService.addAttendee(addAttendeeCommand);

            // Assert
            assertThat(result).isEqualTo("Event capacity reached and user has been added to the waitlist");
            assertThat(event.getWaitlistedUsers()).hasSize(1);
            assertThat(event.getAttendees()).hasSize(1);
        }
    }
}
