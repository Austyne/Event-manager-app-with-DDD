package com.campus.eventmanager.shared.application.adapters;

import org.springframework.stereotype.Component;

@Component
public interface PasswordHasher {
    String encode (String password);
}
