package com.campus.eventmanager.iam.domain.model;

import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;

import java.util.UUID;

public record TokenPayload(
        UUID userId,
        String username,
        Role role,
        UserAccountStatus status
) {}
