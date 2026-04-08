package com.campus.eventmanager.catalog.user.application.dto;

import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;

public record UserResponse (
        String userId,
        String name,
        String email,
        Role role,
        UserAccountStatus status
) {
}
