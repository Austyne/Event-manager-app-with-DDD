package com.campus.eventmanager.catalog.event.application.repository;

import java.util.List;
import java.util.Optional;


import org.springframework.stereotype.Repository;

import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;



@Repository
public interface EventRepository {
    Optional<Event> getEventById (EventId id);

    boolean existsEventByName(String name);

    Event save(Event event);

    void delete(EventId id);

    List<Event> getAllEvents();
}
