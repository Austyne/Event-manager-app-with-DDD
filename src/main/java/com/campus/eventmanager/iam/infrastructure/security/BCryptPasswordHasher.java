package com.campus.eventmanager.iam.infrastructure.security;

import com.campus.eventmanager.shared.application.adapters.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder bCryptPasswordEncoder =
            new BCryptPasswordEncoder(12);

    @Override
    public String encode(String password) {
        return bCryptPasswordEncoder.encode(password);
    }
}
