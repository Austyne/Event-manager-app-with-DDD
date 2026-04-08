package com.campus.eventmanager.catalog.event.application.service.contract;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campus.eventmanager.catalog.event.application.dto.EventDetailsResponse;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;

@Service
public interface EventQueriesService {
    EventDetailsResponse getEventById(EventId id);
    List<EventDetailsResponse> getAllEvents();
}
