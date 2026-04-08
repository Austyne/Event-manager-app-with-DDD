package com.campus.eventmanager.shared.application.adapters;

import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.springframework.stereotype.Component;

// Contract for extracting user credentials from the jwt

@Component
public interface CurrentUserProvider {

    UserId getCurrentUserId();

    String getCurrentUsername();

    Email getCurrentUserEmail();

    boolean hasRole(Role role);

    boolean hasAccountStatus(UserAccountStatus accountStatus);
}
