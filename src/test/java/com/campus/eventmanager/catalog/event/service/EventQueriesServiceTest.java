package com.campus.eventmanager.catalog.event.service;

import com.campus.eventmanager.catalog.event.application.dto.EventDetailsResponse;
import com.campus.eventmanager.catalog.event.application.mapper.EventDTOMapper;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.application.service.impl.EventQueriesServiceImpl;
import com.campus.eventmanager.catalog.event.domain.enums.EventStatus;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventQueriesService Tests")
public class EventQueriesServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventDTOMapper eventDTOMapper;

    @InjectMocks
    private EventQueriesServiceImpl eventQueriesService;

    private EventId eventId;
    private Event event;
    private EventDetailsResponse eventDetailsResponse;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Room room;
    private EventName eventName;

    @BeforeEach
    void setUp() {
        eventId = new EventId(UUID.randomUUID());
        startDateTime = LocalDateTime.of(2025, 12, 20, 10, 0);
        endDateTime = LocalDateTime.of(2025, 12, 20, 12, 0);
        eventName = new EventName("Tech Conference 2025");
        room = new Room(new RoomName("Conference Hall A"), 100, new UserId(UUID.randomUUID()));

        event = new Event(startDateTime, endDateTime, 50, room, eventName);
        event.setId(eventId);
        event.setStatus(EventStatus.PENDING);

        eventDetailsResponse = new EventDetailsResponse(
                eventId.value(),
                null,
                startDateTime,
                endDateTime,
                50,
                room,
                eventName);
    }

    @Nested
    @DisplayName("getEventById Tests")
    class GetEventByIdTests {

        @Test
        @DisplayName("Should return event details when event exists")
        void shouldReturnEventDetailsSuccessfully() {
            // Arrange
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventDTOMapper.toDetailsResponse(event)).willReturn(eventDetailsResponse);

            // Act
            EventDetailsResponse result = eventQueriesService.getEventById(eventId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(eventDetailsResponse);
            assertThat(result.eventId()).isEqualTo(eventId.value());
            assertThat(result.name()).isEqualTo(eventName);
            assertThat(result.startDateTime()).isEqualTo(startDateTime);
            assertThat(result.endDateTime()).isEqualTo(endDateTime);
            assertThat(result.capacity()).isEqualTo(50);
            assertThat(result.room()).isEqualTo(room);

            verify(eventRepository, times(1)).getEventById(eventId);
            verify(eventDTOMapper, times(1)).toDetailsResponse(event);
            verifyNoMoreInteractions(eventRepository, eventDTOMapper);
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when event does not exist")
        void shouldThrowExceptionWhenEventNotFound() {
            // Arrange
            given(eventRepository.getEventById(eventId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> eventQueriesService.getEventById(eventId))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Event not found");

            verify(eventRepository, times(1)).getEventById(eventId);
            verify(eventDTOMapper, never()).toDetailsResponse(any());
            verifyNoMoreInteractions(eventRepository, eventDTOMapper);
        }

        @Test
        @DisplayName("Should call repository with correct event ID")
        void shouldCallRepositoryWithCorrectId() {
            // Arrange
            EventId specificId = new EventId(UUID.randomUUID());
            Event specificEvent = new Event(startDateTime, endDateTime, 30, room, eventName);
            specificEvent.setId(specificId);

            given(eventRepository.getEventById(specificId)).willReturn(Optional.of(specificEvent));
            given(eventDTOMapper.toDetailsResponse(specificEvent)).willReturn(eventDetailsResponse);

            // Act
            eventQueriesService.getEventById(specificId);

            // Assert
            verify(eventRepository).getEventById(specificId);
            verify(eventDTOMapper).toDetailsResponse(specificEvent);
        }

        @Test
        @DisplayName("Should handle event with null optional fields gracefully")
        void shouldHandleEventWithNullFields() {
            // Arrange
            Event eventWithNulls = new Event(startDateTime, endDateTime, 50, room, eventName);
            eventWithNulls.setId(eventId);
            eventWithNulls.setOrganizer(null);
            eventWithNulls.setBooking(null);

            EventDetailsResponse responseWithNulls = new EventDetailsResponse(
                    eventId.value(),
                    null,
                    startDateTime,
                    endDateTime,
                    50,
                    room,
                    eventName);

            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(eventWithNulls));
            given(eventDTOMapper.toDetailsResponse(eventWithNulls)).willReturn(responseWithNulls);

            // Act
            EventDetailsResponse result = eventQueriesService.getEventById(eventId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.organizer()).isNull();
            verify(eventRepository).getEventById(eventId);
            verify(eventDTOMapper).toDetailsResponse(eventWithNulls);
        }

        @Test
        @DisplayName("Should verify mapper is called with correct event")
        void shouldVerifyMapperIsCalledWithCorrectEvent() {
            // Arrange
            given(eventRepository.getEventById(eventId)).willReturn(Optional.of(event));
            given(eventDTOMapper.toDetailsResponse(event)).willReturn(eventDetailsResponse);

            // Act
            eventQueriesService.getEventById(eventId);

            // Assert
            verify(eventDTOMapper).toDetailsResponse(eq(event));
        }
    }

    @Nested
    @DisplayName("getAllEvents Tests")
    class GetAllEventsTests {

        @Test
        @DisplayName("Should return list of all events when events exist")
        void shouldReturnAllEventsSuccessfully() {
            // Arrange
            Event event1 = new Event(startDateTime, endDateTime, 50, room, eventName);
            event1.setId(new EventId(UUID.randomUUID()));

            Event event2 = new Event(
                    startDateTime.plusDays(1),
                    endDateTime.plusDays(1),
                    30,
                    room,
                    new EventName("Workshop 2025"));
            event2.setId(new EventId(UUID.randomUUID()));

            List<Event> events = List.of(event1, event2);

            EventDetailsResponse response1 = new EventDetailsResponse(
                    event1.getId().value(),
                    null,
                    event1.getStartDateTime(),
                    event1.getEndDateTime(),
                    event1.getCapacity(),
                    event1.getRoom(),
                    event1.getName());

            EventDetailsResponse response2 = new EventDetailsResponse(
                    event2.getId().value(),
                    null,
                    event2.getStartDateTime(),
                    event2.getEndDateTime(),
                    event2.getCapacity(),
                    event2.getRoom(),
                    event2.getName());

            List<EventDetailsResponse> expectedResponses = List.of(response1, response2);

            given(eventRepository.getAllEvents()).willReturn(events);
            given(eventDTOMapper.toDetailsResponseList(events)).willReturn(expectedResponses);

            // Act
            List<EventDetailsResponse> result = eventQueriesService.getAllEvents();

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).containsExactlyElementsOf(expectedResponses);

            verify(eventRepository, times(1)).getAllEvents();
            verify(eventDTOMapper, times(1)).toDetailsResponseList(events);
            verifyNoMoreInteractions(eventRepository, eventDTOMapper);
        }

        @Test
        @DisplayName("Should return empty list when no events exist")
        void shouldReturnEmptyListWhenNoEvents() {
            // Arrange
            List<Event> emptyEventList = Collections.emptyList();
            List<EventDetailsResponse> emptyResponseList = Collections.emptyList();

            given(eventRepository.getAllEvents()).willReturn(emptyEventList);
            given(eventDTOMapper.toDetailsResponseList(emptyEventList)).willReturn(emptyResponseList);

            // Act
            List<EventDetailsResponse> result = eventQueriesService.getAllEvents();

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();

            verify(eventRepository, times(1)).getAllEvents();
            verify(eventDTOMapper, times(1)).toDetailsResponseList(emptyEventList);
            verifyNoMoreInteractions(eventRepository, eventDTOMapper);
        }

        @Test
        @DisplayName("Should return single event in list")
        void shouldReturnSingleEventInList() {
            // Arrange
            List<Event> singleEventList = List.of(event);
            List<EventDetailsResponse> singleResponseList = List.of(eventDetailsResponse);

            given(eventRepository.getAllEvents()).willReturn(singleEventList);
            given(eventDTOMapper.toDetailsResponseList(singleEventList)).willReturn(singleResponseList);

            // Act
            List<EventDetailsResponse> result = eventQueriesService.getAllEvents();

            // Assert
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(eventDetailsResponse);

            verify(eventRepository, times(1)).getAllEvents();
            verify(eventDTOMapper, times(1)).toDetailsResponseList(singleEventList);
        }

        @Test
        @DisplayName("Should call repository and mapper in correct order")
        void shouldCallDependenciesInCorrectOrder() {
            // Arrange
            List<Event> events = new ArrayList<>();
            events.add(event);
            List<EventDetailsResponse> responses = List.of(eventDetailsResponse);

            given(eventRepository.getAllEvents()).willReturn(events);
            given(eventDTOMapper.toDetailsResponseList(events)).willReturn(responses);

            // Act
            eventQueriesService.getAllEvents();

            // Assert
            var inOrder = inOrder(eventRepository, eventDTOMapper);
            inOrder.verify(eventRepository).getAllEvents();
            inOrder.verify(eventDTOMapper).toDetailsResponseList(events);
            verifyNoMoreInteractions(eventRepository, eventDTOMapper);
        }

        @Test
        @DisplayName("Should return multiple events with different statuses")
        void shouldReturnEventsWithDifferentStatuses() {
            // Arrange
            Event pendingEvent = new Event(startDateTime, endDateTime, 40, room, new EventName("Pending Event"));
            pendingEvent.setId(new EventId(UUID.randomUUID()));
            pendingEvent.setStatus(EventStatus.PENDING);

            Event confirmedEvent = new Event(
                    startDateTime.plusDays(1),
                    endDateTime.plusDays(1),
                    60,
                    room,
                    new EventName("Confirmed Event"));
            confirmedEvent.setId(new EventId(UUID.randomUUID()));
            confirmedEvent.setStatus(EventStatus.PENDING);

            Event cancelledEvent = new Event(
                    startDateTime.plusDays(2),
                    endDateTime.plusDays(2),
                    20,
                    room,
                    new EventName("Cancelled Event"));
            cancelledEvent.setId(new EventId(UUID.randomUUID()));
            cancelledEvent.setStatus(EventStatus.CANCELLED);

            List<Event> mixedEvents = List.of(pendingEvent, confirmedEvent, cancelledEvent);

            EventDetailsResponse response1 = mock(EventDetailsResponse.class);
            EventDetailsResponse response2 = mock(EventDetailsResponse.class);
            EventDetailsResponse response3 = mock(EventDetailsResponse.class);
            List<EventDetailsResponse> mixedResponses = List.of(response1, response2, response3);

            given(eventRepository.getAllEvents()).willReturn(mixedEvents);
            given(eventDTOMapper.toDetailsResponseList(mixedEvents)).willReturn(mixedResponses);

            // Act
            List<EventDetailsResponse> result = eventQueriesService.getAllEvents();

            // Assert
            assertThat(result).hasSize(3);
            verify(eventRepository).getAllEvents();
            verify(eventDTOMapper).toDetailsResponseList(mixedEvents);
        }

        @Test
        @DisplayName("Should verify mapper receives exact list from repository")
        void shouldVerifyMapperReceivesExactList() {
            // Arrange
            List<Event> events = List.of(event);
            List<EventDetailsResponse> responses = List.of(eventDetailsResponse);

            given(eventRepository.getAllEvents()).willReturn(events);
            given(eventDTOMapper.toDetailsResponseList(events)).willReturn(responses);

            // Act
            eventQueriesService.getAllEvents();

            // Assert
            verify(eventDTOMapper).toDetailsResponseList(eq(events));
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should handle multiple getEventById calls independently")
        void shouldHandleMultipleGetByIdCallsIndependently() {
            // Arrange
            EventId id1 = new EventId(UUID.randomUUID());
            EventId id2 = new EventId(UUID.randomUUID());

            Event event1 = new Event(startDateTime, endDateTime, 50, room, eventName);
            event1.setId(id1);

            Event event2 = new Event(startDateTime.plusDays(1), endDateTime.plusDays(1), 30, room,
                    new EventName("Event 2"));
            event2.setId(id2);

            EventDetailsResponse response1 = mock(EventDetailsResponse.class);
            EventDetailsResponse response2 = mock(EventDetailsResponse.class);

            given(eventRepository.getEventById(id1)).willReturn(Optional.of(event1));
            given(eventRepository.getEventById(id2)).willReturn(Optional.of(event2));
            given(eventDTOMapper.toDetailsResponse(event1)).willReturn(response1);
            given(eventDTOMapper.toDetailsResponse(event2)).willReturn(response2);

            // Act
            EventDetailsResponse result1 = eventQueriesService.getEventById(id1);
            EventDetailsResponse result2 = eventQueriesService.getEventById(id2);

            // Assert
            assertThat(result1).isEqualTo(response1);
            assertThat(result2).isEqualTo(response2);
            verify(eventRepository).getEventById(id1);
            verify(eventRepository).getEventById(id2);
        }

        @Test
        @DisplayName("Should not cache results between calls")
        void shouldNotCacheResultsBetweenCalls() {
            // Arrange
            given(eventRepository.getEventById(eventId))
                    .willReturn(Optional.of(event))
                    .willReturn(Optional.of(event));
            given(eventDTOMapper.toDetailsResponse(event))
                    .willReturn(eventDetailsResponse);

            // Act
            eventQueriesService.getEventById(eventId);
            eventQueriesService.getEventById(eventId);

            // Assert
            verify(eventRepository, times(2)).getEventById(eventId);
            verify(eventDTOMapper, times(2)).toDetailsResponse(event);
        }
    }
}
