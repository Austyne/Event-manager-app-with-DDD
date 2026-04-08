package com.campus.eventmanager.shared.infrastructure.adapters;

import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.iam.infrastructure.security.SecurityUser;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthenticatedUserException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


@Component
public class CurrentUserProviderImpl implements CurrentUserProvider {

    /**
     * Private helper to extract the authenticated principal.
     * Returns the full SecurityUser object.
     */
    private SecurityUser getSecurityUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthenticatedUserException("No user logged in");
        }

        if (authentication.getPrincipal() instanceof SecurityUser secUser) {
            return secUser;
        }

        throw new UnauthenticatedUserException("Principal is not an instance of SecurityUser");
    }

    @Override
    public UserId getCurrentUserId() {
        return getSecurityUser().getId();
    }

    @Override
    public String getCurrentUsername() {
        return getSecurityUser().getUsername();
    }

    @Override
    public Email getCurrentUserEmail() {
        return getSecurityUser().getEmail();
    }

    @Override
    public boolean hasRole(Role role) {
        String authorityToLookFor = "ROLE_" + role.name();

        return getSecurityUser().getAuthorities().stream()
                .anyMatch(grantedAuthority ->
                        grantedAuthority.getAuthority().equals(authorityToLookFor)
                );
    }

    @Override
    public boolean hasAccountStatus(
            UserAccountStatus status
    ) {
        return getSecurityUser()
                .getStatus()
                .equals(status);
    }
}