package com.campus.eventmanager.catalog.booking.domain.events;

import com.campus.eventmanager.catalog.user.domain.model.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SpotAvailableEvent extends ApplicationEvent {
    private final User user;

    public SpotAvailableEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
}
