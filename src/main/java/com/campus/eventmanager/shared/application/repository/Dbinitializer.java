package com.campus.eventmanager.shared.application.repository;

import com.campus.eventmanager.catalog.attendee.domain.enums.AttendeeStatus;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;
import com.campus.eventmanager.catalog.attendee.infrastructure.entity.AttendeeEntity;
import com.campus.eventmanager.catalog.attendee.infrastructure.persistence.JpaAttendeeRepository;
import com.campus.eventmanager.catalog.booking.infrastructure.entity.BookingEntity;
import com.campus.eventmanager.catalog.booking.infrastructure.persistence.JpaBookingRepository;
import com.campus.eventmanager.catalog.event.domain.enums.EventStatus;
import com.campus.eventmanager.catalog.event.infrastructure.entity.EventEntity;
import com.campus.eventmanager.catalog.event.infrastructure.persistance.JpaEventRepository;
import com.campus.eventmanager.catalog.organizer.infrastructure.entity.OrganizerEntity;
import com.campus.eventmanager.catalog.organizer.infrastructure.persistance.JpaOrganizerRepository;
import com.campus.eventmanager.catalog.room.infrastructure.entity.RoomEntity;
import com.campus.eventmanager.catalog.room.infrastructure.persistance.JpaRoomRepository;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.infrastructure.entity.UserEntity;
import com.campus.eventmanager.catalog.user.infrastructure.persistance.JpaUserRepository;
import com.campus.eventmanager.shared.application.adapters.PasswordHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class Dbinitializer implements CommandLineRunner {

    private final JpaUserRepository userRepository;
    private final JpaRoomRepository roomRepository;
    private final JpaOrganizerRepository organizerRepository;
    private final JpaBookingRepository bookingRepository;
    private final JpaEventRepository eventRepository;
    private final JpaAttendeeRepository attendeeRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting database initialization with seeded data...");

        // Clear existing data
        clearDatabase();

        // Seed data
        List<UUID> userIds = seedUsers();
        List<UUID> roomIds = seedRooms(userIds);
        List<UUID> organizerIds = seedOrganizers(userIds);
        List<UUID> eventIds = seedEvents(roomIds, organizerIds);
        List<UUID> bookingIds = seedBookings(roomIds, eventIds);
        updateEventsWithBookings(eventIds, bookingIds);
        seedAttendees(userIds, organizerIds);

        log.info("Database initialization completed successfully!");
        log.info("Seeded {} users, {} rooms, {} organizers, {} bookings, {} events, and attendees",
                userIds.size(), roomIds.size(), organizerIds.size(), bookingIds.size(), eventIds.size());
    }

    private void clearDatabase() {
        log.info("Clearing existing data...");
        attendeeRepository.deleteAll();
        eventRepository.deleteAll();
        bookingRepository.deleteAll();
        organizerRepository.deleteAll();
        roomRepository.deleteAll();
        userRepository.deleteAll();
    }

    private List<UUID> seedUsers() {
        log.info("Seeding users...");
        List<UserEntity> users = new ArrayList<>();

        // Admin user
        UserEntity admin = new UserEntity();
        admin.setName("admin");
        admin.setEmail("admin@ucll.be");
        admin.setPassword(passwordHasher.encode("Admin123!"));
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserAccountStatus.ACTIVE);
        users.add(admin);

        // Teachers
        UserEntity teacher1 = new UserEntity();
        teacher1.setName("john_doe");
        teacher1.setEmail("john.doe@ucll.be");
        teacher1.setPassword(passwordHasher.encode("Teacher123!"));
        teacher1.setRole(Role.TEACHER);
        teacher1.setStatus(UserAccountStatus.ACTIVE);
        users.add(teacher1);

        UserEntity teacher2 = new UserEntity();
        teacher2.setName("jane_smith");
        teacher2.setEmail("jane.smith@ucll.be");
        teacher2.setPassword(passwordHasher.encode("Teacher123!"));
        teacher2.setRole(Role.TEACHER);
        teacher2.setStatus(UserAccountStatus.ACTIVE);
        users.add(teacher2);

        UserEntity teacher3 = new UserEntity();
        teacher3.setName("mike_johnson");
        teacher3.setEmail("mike.johnson@ucll.be");
        teacher3.setPassword(passwordHasher.encode("Teacher123!"));
        teacher3.setRole(Role.TEACHER);
        teacher3.setStatus(UserAccountStatus.PENDING);
        users.add(teacher3);

        // Students
        UserEntity student1 = new UserEntity();
        student1.setName("alice_wilson");
        student1.setEmail("alice.wilson@student.ucll.be");
        student1.setPassword(passwordHasher.encode("Student123!"));
        student1.setRole(Role.STUDENT);
        student1.setStatus(UserAccountStatus.ACTIVE);
        users.add(student1);

        UserEntity student2 = new UserEntity();
        student2.setName("bob_anderson");
        student2.setEmail("bob.anderson@student.ucll.be");
        student2.setPassword(passwordHasher.encode("Student123!"));
        student2.setRole(Role.STUDENT);
        student2.setStatus(UserAccountStatus.ACTIVE);
        users.add(student2);

        UserEntity student3 = new UserEntity();
        student3.setName("carol_martinez");
        student3.setEmail("carol.martinez@student.ucll.be");
        student3.setPassword(passwordHasher.encode("Student123!"));
        student3.setRole(Role.STUDENT);
        student3.setStatus(UserAccountStatus.ACTIVE);
        users.add(student3);

        UserEntity student4 = new UserEntity();
        student4.setName("david_lee");
        student4.setEmail("david.lee@student.ucll.be");
        student4.setPassword(passwordHasher.encode("Student123!"));
        student4.setRole(Role.STUDENT);
        student4.setStatus(UserAccountStatus.ACTIVE);
        users.add(student4);

        List<UserEntity> savedUsers = userRepository.saveAll(users);
        log.info("Seeded {} users", savedUsers.size());
        return savedUsers.stream().map(UserEntity::getUserId).toList();
    }

    private List<UUID> seedRooms(List<UUID> userIds) {
        log.info("Seeding rooms...");
        List<RoomEntity> rooms = new ArrayList<>();
        Instant now = Instant.now();

        RoomEntity room1 = new RoomEntity();
        room1.setName("Auditorium A");
        room1.setCapacity(200);
        room1.setUpdatedBy(userIds.get(0)); // Admin
        room1.setUpdatedAt(now);
        rooms.add(room1);

        RoomEntity room2 = new RoomEntity();
        room2.setName("Lecture Hall B");
        room2.setCapacity(100);
        room2.setUpdatedBy(userIds.get(0));
        room2.setUpdatedAt(now);
        rooms.add(room2);

        RoomEntity room3 = new RoomEntity();
        room3.setName("Computer Lab C");
        room3.setCapacity(50);
        room3.setUpdatedBy(userIds.get(0));
        room3.setUpdatedAt(now);
        rooms.add(room3);

        RoomEntity room4 = new RoomEntity();
        room4.setName("Seminar Room D");
        room4.setCapacity(30);
        room4.setUpdatedBy(userIds.get(0));
        room4.setUpdatedAt(now);
        rooms.add(room4);

        RoomEntity room5 = new RoomEntity();
        room5.setName("Workshop E");
        room5.setCapacity(40);
        room5.setUpdatedBy(userIds.get(0));
        room5.setUpdatedAt(now);
        rooms.add(room5);

        List<RoomEntity> savedRooms = roomRepository.saveAll(rooms);
        log.info("Seeded {} rooms", savedRooms.size());
        return savedRooms.stream().map(RoomEntity::getId).toList();
    }

    private List<UUID> seedOrganizers(List<UUID> userIds) {
        log.info("Seeding organizers...");
        List<OrganizerEntity> organizers = new ArrayList<>();

        // Teacher1 and Teacher2 are organizers
        OrganizerEntity organizer1 = new OrganizerEntity();
        organizer1.setUserId(userIds.get(1)); // john_doe
        organizers.add(organizer1);

        OrganizerEntity organizer2 = new OrganizerEntity();
        organizer2.setUserId(userIds.get(2)); // jane_smith
        organizers.add(organizer2);

        List<OrganizerEntity> savedOrganizers = organizerRepository.saveAll(organizers);
        log.info("Seeded {} organizers", savedOrganizers.size());
        return savedOrganizers.stream().map(OrganizerEntity::getId).toList();
    }

    private List<UUID> seedBookings(List<UUID> roomIds, List<UUID> eventIds) {
        log.info("Seeding bookings...");
        List<BookingEntity> bookings = new ArrayList<>();
        Instant now = Instant.now();

        // Booking 1: Room 1 - Tomorrow 9:00 to 11:00
        BookingEntity booking1 = new BookingEntity();
        booking1.setRoomId(roomIds.get(0));
        booking1.setEventId(eventIds.get(0));
        booking1.setStartTime(now.plus(1, ChronoUnit.DAYS).plus(9, ChronoUnit.HOURS));
        booking1.setEndTime(now.plus(1, ChronoUnit.DAYS).plus(11, ChronoUnit.HOURS));
        booking1.setUpdatedBy(null);
        booking1.setUpdatedAt(now);
        bookings.add(booking1);

        // Booking 2: Room 2 - Tomorrow 14:00 to 16:00
        BookingEntity booking2 = new BookingEntity();
        booking2.setRoomId(roomIds.get(1));
        booking2.setEventId(eventIds.get(1));
        booking2.setStartTime(now.plus(1, ChronoUnit.DAYS).plus(14, ChronoUnit.HOURS));
        booking2.setEndTime(now.plus(1, ChronoUnit.DAYS).plus(16, ChronoUnit.HOURS));
        booking2.setUpdatedBy(null);
        booking2.setUpdatedAt(now);
        bookings.add(booking2);

        // Booking 3: Room 3 - Day after tomorrow 10:00 to 12:00
        BookingEntity booking3 = new BookingEntity();
        booking3.setRoomId(roomIds.get(2));
        booking3.setEventId(eventIds.get(2));
        booking3.setStartTime(now.plus(2, ChronoUnit.DAYS).plus(10, ChronoUnit.HOURS));
        booking3.setEndTime(now.plus(2, ChronoUnit.DAYS).plus(12, ChronoUnit.HOURS));
        booking3.setUpdatedBy(null);
        booking3.setUpdatedAt(now);
        bookings.add(booking3);

        // Booking 4: Room 4 - Day after tomorrow 15:00 to 17:00
        BookingEntity booking4 = new BookingEntity();
        booking4.setRoomId(roomIds.get(3));
        booking4.setEventId(eventIds.get(3));
        booking4.setStartTime(now.plus(2, ChronoUnit.DAYS).plus(15, ChronoUnit.HOURS));
        booking4.setEndTime(now.plus(2, ChronoUnit.DAYS).plus(17, ChronoUnit.HOURS));
        booking4.setUpdatedBy(null);
        booking4.setUpdatedAt(now);
        bookings.add(booking4);

        // Booking 5: Room 5 - 3 days from now 13:00 to 15:00
        BookingEntity booking5 = new BookingEntity();
        booking5.setRoomId(roomIds.get(4));
        booking5.setEventId(eventIds.get(4));
        booking5.setStartTime(now.plus(3, ChronoUnit.DAYS).plus(13, ChronoUnit.HOURS));
        booking5.setEndTime(now.plus(3, ChronoUnit.DAYS).plus(15, ChronoUnit.HOURS));
        booking5.setUpdatedBy(null);
        booking5.setUpdatedAt(now);
        bookings.add(booking5);

        List<BookingEntity> savedBookings = bookingRepository.saveAll(bookings);
        log.info("Seeded {} bookings", savedBookings.size());
        return savedBookings.stream().map(BookingEntity::getId).toList();
    }

    private List<UUID> seedEvents(List<UUID> roomIds, List<UUID> organizerIds) {
        log.info("Seeding events...");
        List<EventEntity> events = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // Event 1: Java Programming Workshop
        EventEntity event1 = new EventEntity();
        event1.setName("Java Programming Workshop");
        event1.setBookingId(null); // Will be set after booking creation
        event1.setOrganizerId(organizerIds.get(0));
        event1.setRoomId(roomIds.get(0));
        event1.setStartDateTime(now.plusDays(1).withHour(9).withMinute(0));
        event1.setEndDateTime(now.plusDays(1).withHour(11).withMinute(0));
        event1.setCapacity(50);
        event1.setStatus(EventStatus.ACTIVE);
        events.add(event1);

        // Event 2: Web Development Seminar
        EventEntity event2 = new EventEntity();
        event2.setName("Web Development Seminar");
        event2.setBookingId(null);
        event2.setOrganizerId(organizerIds.get(1));
        event2.setRoomId(roomIds.get(1));
        event2.setStartDateTime(now.plusDays(1).withHour(14).withMinute(0));
        event2.setEndDateTime(now.plusDays(1).withHour(16).withMinute(0));
        event2.setCapacity(30);
        event2.setStatus(EventStatus.ACTIVE);
        events.add(event2);

        // Event 3: Database Design Tutorial
        EventEntity event3 = new EventEntity();
        event3.setName("Database Design Tutorial");
        event3.setBookingId(null);
        event3.setOrganizerId(organizerIds.get(0));
        event3.setRoomId(roomIds.get(2));
        event3.setStartDateTime(now.plusDays(2).withHour(10).withMinute(0));
        event3.setEndDateTime(now.plusDays(2).withHour(12).withMinute(0));
        event3.setCapacity(25);
        event3.setStatus(EventStatus.ACTIVE);
        events.add(event3);

        // Event 4: Software Architecture Talk
        EventEntity event4 = new EventEntity();
        event4.setName("Software Architecture Talk");
        event4.setBookingId(null);
        event4.setOrganizerId(organizerIds.get(1));
        event4.setRoomId(roomIds.get(3));
        event4.setStartDateTime(now.plusDays(2).withHour(15).withMinute(0));
        event4.setEndDateTime(now.plusDays(2).withHour(17).withMinute(0));
        event4.setCapacity(20);
        event4.setStatus(EventStatus.ACTIVE);
        events.add(event4);

        // Event 5: Agile Methodology Workshop
        EventEntity event5 = new EventEntity();
        event5.setName("Agile Methodology Workshop");
        event5.setBookingId(null);
        event5.setOrganizerId(organizerIds.get(0));
        event5.setRoomId(roomIds.get(4));
        event5.setStartDateTime(now.plusDays(3).withHour(13).withMinute(0));
        event5.setEndDateTime(now.plusDays(3).withHour(15).withMinute(0));
        event5.setCapacity(35);
        event5.setStatus(EventStatus.ACTIVE);
        events.add(event5);

        List<EventEntity> savedEvents = eventRepository.saveAll(events);
        log.info("Seeded {} events", savedEvents.size());
        return savedEvents.stream().map(EventEntity::getId).toList();
    }

    private void updateEventsWithBookings(List<UUID> eventIds, List<UUID> bookingIds) {
        log.info("Updating events with booking IDs...");
        for (int i = 0; i < eventIds.size(); i++) {
            EventEntity event = eventRepository.findById(eventIds.get(i)).orElseThrow();
            event.setBookingId(bookingIds.get(i));
            eventRepository.save(event);
        }
        log.info("Updated {} events with booking IDs", eventIds.size());
    }

    private void seedAttendees(List<UUID> userIds, List<UUID> organizerIds) {
        log.info("Seeding attendees...");
        List<AttendeeEntity> attendees = new ArrayList<>();

        // Students as attendees for organizer 1 (john_doe)
        AttendeeEntity attendee1 = new AttendeeEntity();
        attendee1.setUserId(userIds.get(4)); // alice_wilson
        attendee1.setOrganizerId(organizerIds.get(0));
        attendee1.setStatus(AttendeeStatus.CONFIRMED);
        attendees.add(attendee1);

        AttendeeEntity attendee2 = new AttendeeEntity();
        attendee2.setUserId(userIds.get(5)); // bob_anderson
        attendee2.setOrganizerId(organizerIds.get(0));
        attendee2.setStatus(AttendeeStatus.CONFIRMED);
        attendees.add(attendee2);

        // Students as attendees for organizer 2 (jane_smith)
        AttendeeEntity attendee3 = new AttendeeEntity();
        attendee3.setUserId(userIds.get(6)); // carol_martinez
        attendee3.setOrganizerId(organizerIds.get(1));
        attendee3.setStatus(AttendeeStatus.CONFIRMED);
        attendees.add(attendee3);

        AttendeeEntity attendee4 = new AttendeeEntity();
        attendee4.setUserId(userIds.get(7)); // david_lee
        attendee4.setOrganizerId(organizerIds.get(1));
        attendee4.setStatus(AttendeeStatus.CONFIRMED);
        attendees.add(attendee4);

        List<AttendeeEntity> savedAttendees = attendeeRepository.saveAll(attendees);
        log.info("Seeded {} attendees", savedAttendees.size());
    }
}
