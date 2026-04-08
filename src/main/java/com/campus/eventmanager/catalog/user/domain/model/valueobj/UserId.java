package com.campus.eventmanager.catalog.user.domain.model.valueobj;

import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID value) {

    public UserId {
        Assert.notNull(value, "UserId cannot be null");
    }

    public UserId() {
        this(UUID.randomUUID());
    }
}
