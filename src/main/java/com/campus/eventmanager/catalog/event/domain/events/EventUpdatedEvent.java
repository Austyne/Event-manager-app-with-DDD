package com.campus.eventmanager.catalog.event.domain.events;

import com.campus.eventmanager.catalog.event.domain.model.Event;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class EventUpdatedEvent extends ApplicationEvent {
    private final Event event;

    public EventUpdatedEvent(Object source, Event event) {
        super(source);
        this.event = event;
    }
}
