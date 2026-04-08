package com.campus.eventmanager.catalog.event.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.campus.eventmanager.catalog.event.application.commands.DeleteEventCommand;
import com.campus.eventmanager.catalog.event.application.dto.CreateEventResponse;
import com.campus.eventmanager.catalog.event.application.dto.EventDetailsResponse;
import com.campus.eventmanager.catalog.event.application.dto.UpdateEventResponse;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventName;

@Mapper(componentModel = "spring")
public interface EventDTOMapper {

    @Mapping(target = "eventId", source = "id")
    @Mapping(target = "name", source = "name")
    CreateEventResponse toCreateResponse(Event domain);

    @Mapping(target = "eventId", source = "id")
    @Mapping(target = "name", source = "name")
    UpdateEventResponse toUpdateResponse(Event domain);

    @Mapping(target = "eventId", source = "id")
    @Mapping(target = "name", source = "name")
    EventDetailsResponse toDetailsResponse(Event domain);

    @Mapping(target = "eventId", source = "id")
    DeleteEventCommand toCommand(EventId id);

    List<EventDetailsResponse> toDetailsResponseList(List<Event> events);

    default java.util.UUID map(EventId eventId) {
        return eventId != null ? eventId.value() : null;
    }

    default String map(EventName eventName) {
        return eventName != null ? eventName.value() : null;
    }

}
