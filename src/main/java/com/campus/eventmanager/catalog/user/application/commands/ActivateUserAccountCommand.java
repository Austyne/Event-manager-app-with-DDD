package com.campus.eventmanager.catalog.user.application.commands;

import java.util.UUID;

public record ActivateUserAccountCommand (
        UUID userId
) {
}
