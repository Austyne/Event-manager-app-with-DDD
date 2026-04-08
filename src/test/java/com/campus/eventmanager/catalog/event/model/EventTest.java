package com.campus.eventmanager.catalog.event.model;

import com.campus.eventmanager.catalog.event.domain.enums.EventStatus;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.InvalidCapacityException;
import com.campus.eventmanager.catalog.event.domain.model.exceptions.InvalidEventDateException;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Event Domain Tests")
public class EventTest {

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private int capacity;
    private Room room;
    private EventName eventName;

    @BeforeEach
    void setUp() {
        startDateTime = LocalDateTime.of(2025, 12, 20, 10, 0);
        endDateTime = LocalDateTime.of(2025, 12, 20, 12, 0);
        capacity = 50;
        eventName = new EventName("Tech Conference 2025");
        room = new Room(new RoomName("Conference Hall A"), 100, new UserId(UUID.randomUUID()));
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create event with valid parameters")
        void shouldCreateEventWithValidParameters() {
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertNotNull(event);
            assertEquals(startDateTime, event.getStartDateTime());
            assertEquals(endDateTime, event.getEndDateTime());
            assertEquals(capacity, event.getCapacity());
            assertEquals(room, event.getRoom());
            assertEquals(eventName, event.getName());
            assertEquals(EventStatus.PENDING, event.getStatus());
            assertNotNull(event.getAttendees());
            assertTrue(event.getAttendees().isEmpty());
            assertNotNull(event.getWaitlistedUsers());
            assertTrue(event.getWaitlistedUsers().isEmpty());
        }

        @Test
        @DisplayName("Should initialize event with empty attendees set")
        void shouldInitializeWithEmptyAttendees() {
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertEquals(Set.of(), event.getAttendees());
        }

        @Test
        @DisplayName("Should initialize event with empty waitlist")
        void shouldInitializeWithEmptyWaitlist() {
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertEquals(List.of(), event.getWaitlistedUsers());
        }

        @Test
        @DisplayName("Should set status to PENDING by default")
        void shouldSetStatusToPendingByDefault() {
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertEquals(EventStatus.PENDING, event.getStatus());
        }
    }

    @Nested
    @DisplayName("Room Assignment Tests")
    class RoomAssignmentTests {

        @Test
        @DisplayName("Should set room when capacity is within room capacity")
        void shouldSetRoomWhenCapacityIsValid() {
            Event event = new Event(startDateTime, endDateTime, 50, room, eventName);
            Room newRoom = new Room(new RoomName("Large Hall"), 200, new UserId(UUID.randomUUID()));

            assertDoesNotThrow(() -> event.setRoom(newRoom));
            assertEquals(newRoom, event.getRoom());
        }

        @Test
        @DisplayName("Should throw exception when event capacity exceeds room capacity")
        void shouldThrowExceptionWhenCapacityExceedsRoomCapacity() {
            Event event = new Event(startDateTime, endDateTime, 150, room, eventName);
            Room smallRoom = new Room(new RoomName("Small Room"), 50, new UserId(UUID.randomUUID()));

            InvalidCapacityException exception = assertThrows(
                    InvalidCapacityException.class,
                    () -> event.setRoom(smallRoom));

            assertEquals("Event capacity cannot exceed room capacity", exception.getMessage());
        }

        @Test
        @DisplayName("Should allow room change when capacity equals room capacity")
        void shouldAllowRoomChangeWhenCapacityEqualsRoomCapacity() {
            Event event = new Event(startDateTime, endDateTime, 100, room, eventName);
            Room exactRoom = new Room(new RoomName("Exact Fit Room"), 100, new UserId(UUID.randomUUID()));

            assertDoesNotThrow(() -> event.setRoom(exactRoom));
            assertEquals(exactRoom, event.getRoom());
        }
    }

    @Nested
    @DisplayName("Date Validation Tests")
    class DateValidationTests {

        @Test
        @DisplayName("Should throw exception when start date is after end date")
        void shouldThrowExceptionWhenStartDateIsAfterEndDate() {
            LocalDateTime lateStart = LocalDateTime.of(2025, 12, 20, 14, 0);
            LocalDateTime earlyEnd = LocalDateTime.of(2025, 12, 20, 12, 0);
            Event event = new Event(startDateTime, earlyEnd, capacity, room, eventName);

            InvalidEventDateException exception = assertThrows(
                    InvalidEventDateException.class,
                    () -> event.startDateTime(lateStart));

            assertEquals("Event start date cannot be after end date", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when end date is before start date")
        void shouldThrowExceptionWhenEndDateIsBeforeStartDate() {
            LocalDateTime earlyEnd = LocalDateTime.of(2025, 12, 20, 8, 0);
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            InvalidEventDateException exception = assertThrows(
                    InvalidEventDateException.class,
                    () -> event.setEndDateTime(earlyEnd));

            assertEquals("Event end date cannot be before start date", exception.getMessage());
        }

        @Test
        @DisplayName("Should allow setting start date when it's before end date")
        void shouldAllowSettingStartDateWhenBeforeEndDate() {
            LocalDateTime validStart = LocalDateTime.of(2025, 12, 20, 9, 0);
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertDoesNotThrow(() -> event.startDateTime(validStart));
        }

        @Test
        @DisplayName("Should allow setting end date when it's after start date")
        void shouldAllowSettingEndDateWhenAfterStartDate() {
            LocalDateTime validEnd = LocalDateTime.of(2025, 12, 20, 15, 0);
            Event event = new Event(startDateTime, endDateTime, capacity, room, eventName);

            assertDoesNotThrow(() -> event.setEndDateTime(validEnd));
        }

        @Test
        @DisplayName("Should allow setting start date when end date is null")
        void shouldAllowSettingStartDateWhenEndDateIsNull() {
            Event event = new Event(startDateTime, null, capacity, room, eventName);

            LocalDateTime newStart = LocalDateTime.of(2025, 12, 21, 10, 0);
            assertDoesNotThrow(() -> event.startDateTime(newStart));
        }

        @Test
        @DisplayName("Should allow setting end date when start date is null")
        void shouldAllowSettingEndDateWhenStartDateIsNull() {
            Event event = new Event(null, endDateTime, capacity, room, eventName);

            LocalDateTime newEnd = LocalDateTime.of(2025, 12, 21, 12, 0);
            assertDoesNotThrow(() -> event.setEndDateTime(newEnd));
        }
    }

    @Nested
    @DisplayName("Event Name Tests")
    class EventNameTests {

        @Test
        @DisplayName("Should create event with valid name")
        void shouldCreateEventWithValidName() {
            EventName name = new EventName("Annual Tech Summit");
            Event event = new Event(startDateTime, endDateTime, capacity, room, name);

            assertEquals(name, event.getName());
            assertEquals("Annual Tech Summit", event.getName().value());
        }

        @Test
        @DisplayName("Should throw exception when event name is null")
        void shouldThrowExceptionWhenNameIsNull() {
            assertThrows(IllegalArgumentException.class, () -> new EventName(null));
        }

        @Test
        @DisplayName("Should throw exception when event name is blank")
        void shouldThrowExceptionWhenNameIsBlank() {
            assertThrows(IllegalArgumentException.class, () -> new EventName("   "));
        }

        @Test
        @DisplayName("Should throw exception when event name is empty")
        void shouldThrowExceptionWhenNameIsEmpty() {
            assertThrows(IllegalArgumentException.class, () -> new EventName(""));
        }
    }

    @Nested
    @DisplayName("Capacity Tests")
    class CapacityTests {

        @Test
        @DisplayName("Should allow setting capacity within room limits")
        void shouldAllowSettingCapacityWithinRoomLimits() {
            Event event = new Event(startDateTime, endDateTime, 50, room, eventName);

            event.setCapacity(75);
            assertEquals(75, event.getCapacity());
        }

        @Test
        @DisplayName("Should create event with zero capacity")
        void shouldCreateEventWithZeroCapacity() {
            Event event = new Event(startDateTime, endDateTime, 0, room, eventName);

            assertEquals(0, event.getCapacity());
        }

        @Test
        @DisplayName("Should create event with negative capacity")
        void shouldCreateEventWithNegativeCapacity() {
            Event event = new Event(startDateTime, endDateTime, -1, room, eventName);

            assertEquals(-1, event.getCapacity());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("Should be equal when IDs are the same")
        void shouldBeEqualWhenIdsAreSame() {
            Event event1 = new Event(startDateTime, endDateTime, capacity, room, eventName);
            Event event2 = new Event(startDateTime, endDateTime, capacity, room, eventName);

            // Set the same ID on both events
            EventId sameId = new EventId(UUID.randomUUID());
            event1.setId(sameId);
            event2.setId(sameId);

            assertEquals(event1, event2);
            assertEquals(event1.hashCode(), event2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when IDs are different")
        void shouldNotBeEqualWhenIdsAreDifferent() {
            Event event1 = new Event(startDateTime, endDateTime, capacity, room, eventName);
            Event event2 = new Event(startDateTime, endDateTime, capacity, room, eventName);

            // Set different IDs
            event1.setId(new EventId(UUID.randomUUID()));
            event2.setId(new EventId(UUID.randomUUID()));

            assertNotEquals(event1, event2);
        }

        @Test
        @DisplayName("Should be equal when both IDs are null")
        void shouldBeEqualWhenBothIdsAreNull() {
            Event event1 = new Event(startDateTime, endDateTime, capacity, room, eventName);
            Event event2 = new Event(startDateTime, endDateTime, capacity, room, eventName);

            // Both IDs are null by default
            assertEquals(event1, event2);
            assertEquals(event1.hashCode(), event2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal when one has ID and other is null")
        void shouldNotBeEqualWhenOneHasIdAndOtherIsNull() {
            Event event1 = new Event(startDateTime, endDateTime, capacity, room, eventName);
            Event event2 = new Event(startDateTime, endDateTime, capacity, room, eventName);

            event1.setId(new EventId(UUID.randomUUID()));
            // event2 has null ID

            assertNotEquals(event1, event2);
        }
    }
}
