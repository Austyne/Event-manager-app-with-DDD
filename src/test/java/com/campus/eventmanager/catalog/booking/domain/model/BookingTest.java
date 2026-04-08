package com.campus.eventmanager.catalog.booking.domain.model;

import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    private static final EventId EVENT_ID = new EventId();
    private static final RoomId ROOM_ID = new RoomId();
    private static final Instant NOW = Instant.now();
    private static final Instant START = NOW.plus(1, ChronoUnit.HOURS);
    private static final Instant END = NOW.plus(2, ChronoUnit.HOURS);

    @Test
    void constructor_withValidParameters_createsBooking() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertEquals(EVENT_ID, booking.getEventId());
        assertEquals(ROOM_ID, booking.getRoomId());
        assertEquals(START, booking.getStartTime());
        assertEquals(END, booking.getEndTime());
    }

    @Test
    void setStartTime_withNull_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setStartTime(null));
    }

    @Test
    void setStartTime_afterEndTime_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setStartTime(END.plus(1, ChronoUnit.HOURS)));
    }

    @Test
    void setEndTime_withNull_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setEndTime(null));
    }

    @Test
    void setEndTime_beforeStartTime_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setEndTime(START.minus(1, ChronoUnit.HOURS)));
    }

    @Test
    void setEventId_withNull_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setEventId(null));
    }

    @Test
    void setRoomId_withNull_throwsException() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertThrows(IllegalArgumentException.class, 
            () -> booking.setRoomId(null));
    }

    @Test
    void isActive_whenCurrentTimeInRange_returnsTrue() {
        Instant past = NOW.minus(1, ChronoUnit.HOURS);
        Instant future = NOW.plus(1, ChronoUnit.HOURS);
        Booking booking = new Booking(EVENT_ID, ROOM_ID, past, future);
        
        assertTrue(booking.isActive());
    }

    @Test
    void isActive_whenCurrentTimeBeforeRange_returnsFalse() {
        Instant future1 = NOW.plus(1, ChronoUnit.HOURS);
        Instant future2 = NOW.plus(2, ChronoUnit.HOURS);
        Booking booking = new Booking(EVENT_ID, ROOM_ID, future1, future2);
        
        assertFalse(booking.isActive());
    }

    @Test
    void isActive_whenCurrentTimeAfterRange_returnsFalse() {
        Instant past1 = NOW.minus(2, ChronoUnit.HOURS);
        Instant past2 = NOW.minus(1, ChronoUnit.HOURS);
        Booking booking = new Booking(EVENT_ID, ROOM_ID, past1, past2);
        
        assertFalse(booking.isActive());
    }

    @Test
    void overlaps_withOverlappingBookingSameRoom_returnsTrue() {
        Booking booking1 = new Booking(EVENT_ID, ROOM_ID, START, END);
        Instant overlappingStart = START.plus(30, ChronoUnit.MINUTES);
        Instant overlappingEnd = END.plus(30, ChronoUnit.MINUTES);
        Booking booking2 = new Booking(EVENT_ID, ROOM_ID, overlappingStart, overlappingEnd);
        
        assertTrue(booking1.overlaps(booking2));
        assertTrue(booking2.overlaps(booking1));
    }

    @Test
    void overlaps_withNonOverlappingBookingSameRoom_returnsFalse() {
        Booking booking1 = new Booking(EVENT_ID, ROOM_ID, START, END);
        Instant laterStart = END.plus(1, ChronoUnit.HOURS);
        Instant laterEnd = laterStart.plus(1, ChronoUnit.HOURS);
        Booking booking2 = new Booking(EVENT_ID, ROOM_ID, laterStart, laterEnd);
        
        assertFalse(booking1.overlaps(booking2));
        assertFalse(booking2.overlaps(booking1));
    }

    @Test
    void overlaps_withDifferentRoom_returnsFalse() {
        Booking booking1 = new Booking(EVENT_ID, ROOM_ID, START, END);
        RoomId differentRoom = new RoomId();
        Booking booking2 = new Booking(EVENT_ID, differentRoom, START, END);
        
        assertFalse(booking1.overlaps(booking2));
    }

    @Test
    void overlaps_withNull_returnsFalse() {
        Booking booking = new Booking(EVENT_ID, ROOM_ID, START, END);
        
        assertFalse(booking.overlaps(null));
    }

    @Test
    void overlaps_withAdjacentBookings_returnsFalse() {
        Booking booking1 = new Booking(EVENT_ID, ROOM_ID, START, END);
        Booking booking2 = new Booking(EVENT_ID, ROOM_ID, END, END.plus(1, ChronoUnit.HOURS));
        
        assertFalse(booking1.overlaps(booking2));
        assertFalse(booking2.overlaps(booking1));
    }
}
