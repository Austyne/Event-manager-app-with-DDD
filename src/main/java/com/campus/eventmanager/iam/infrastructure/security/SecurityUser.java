package com.campus.eventmanager.iam.infrastructure.security;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class SecurityUser implements UserDetails {

    private final UserAuthDTO user;

    public SecurityUser(UserAuthDTO user) {
        this.user = user;
    }

    // For each role in user creates a SimpleGrantedAuthority
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority("ROLE_" + user.role().toString())
        );
    }

    @Override
    public String getPassword() {
        return user.password();
    }

    @Override
    public String getUsername() {
        return user.name();
    }

    public Email getEmail() {
        return user.email();
    }

    public UserId getId() {
        return user.userId();
    }

    public UserAccountStatus getStatus () {
        return user.status();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}