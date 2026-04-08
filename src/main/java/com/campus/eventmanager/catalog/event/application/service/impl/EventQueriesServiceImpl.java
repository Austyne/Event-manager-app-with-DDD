package com.campus.eventmanager.catalog.event.application.service.impl;

import com.campus.eventmanager.catalog.event.application.dto.EventDetailsResponse;
import com.campus.eventmanager.catalog.event.application.mapper.EventDTOMapper;
import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.application.service.contract.EventQueriesService;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional(readOnly = true)
@Service
public class EventQueriesServiceImpl implements EventQueriesService {
    private final EventRepository eventRepository;
    private final EventDTOMapper eventDTOMapper;

    public EventQueriesServiceImpl(
            EventRepository eventRepository,
            EventDTOMapper eventDTOMapper) {
        this.eventRepository = eventRepository;
        this.eventDTOMapper = eventDTOMapper;
    }

    @Override
    public EventDetailsResponse getEventById(EventId id) {
        Event event = eventRepository.getEventById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        return eventDTOMapper.toDetailsResponse(event);
    }

    @Override
    public List<EventDetailsResponse> getAllEvents() {
        List<Event> events = eventRepository.getAllEvents();
        return eventDTOMapper.toDetailsResponseList(events);
    }

}
