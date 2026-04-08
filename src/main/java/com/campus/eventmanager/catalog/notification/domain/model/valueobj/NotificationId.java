package com.campus.eventmanager.catalog.notification.domain.model.valueobj;

import java.util.UUID;

public record NotificationId(UUID value) {
    public NotificationId {
        if (value == null) {
            throw new IllegalArgumentException("NotificationId cannot be null");
        }
    }

    public NotificationId() {
        this(UUID.randomUUID());
    }
}
