package com.campus.eventmanager.catalog.user.application.dto;

import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

public record UserAuthDTO (
        UserId userId,
        String name,
        Email email,
        String password,
        Role role,
        UserAccountStatus status
) {
}
