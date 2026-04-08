package com.campus.eventmanager.iam.application.service.contract;

import com.campus.eventmanager.iam.domain.model.TokenPayload;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public interface TokenProviderService {

    /**
     * Generates a token with the proportionate key
     */
    String generateToken(TokenPayload payload);

    /**
     * Takes the username from the token
     */
    TokenPayload extractPayload(String token);

    /**
     *  Token validation
     *  Looks for date expiration and valid username & password
     */
    boolean validateToken(String token, UserDetails userDetails);

    String extractAuthToken(HttpServletRequest request);

    Duration tokenTtl(String token);

}
