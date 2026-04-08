package com.campus.eventmanager.iam.infrastructure.security;

import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.iam.application.service.contract.TokenProviderService;
import com.campus.eventmanager.iam.domain.model.TokenPayload;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService implements TokenProviderService {

    @Value("${app.secret.key}")
    private String secretKey;

    public JwtService() {
        // Call to get a secret key for signing the jwt
//        generateSecretKey();
    }

    /**
     * Returns the private key value
     */
    private Key getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public void generateSecretKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
            SecretKey key = keyGenerator.generateKey();
            System.out.println(java.util.Base64.getEncoder().encodeToString(key.getEncoded()));
            Base64.getEncoder().encodeToString(key.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating secret key: " + e);
        }
    }

    @Override
    public String generateToken(TokenPayload payload) {
        Map<String, Object> claims = new HashMap<>();

        // Add extra claims
        claims.put("role", "ROLE_" + payload.role().name());
        claims.put("userId", payload.userId());
        claims.put("status", payload.status());

        long JWT_EXPIRATION = 1000 * 60 * 30;
        return Jwts.builder()
                .claims(claims)
                .subject(payload.username())
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .issuedAt(new Date(System.currentTimeMillis()))
                // 30 minutes for token expiration
                .expiration( new Date(System.currentTimeMillis() + JWT_EXPIRATION) )
                .compact();
    }

    @Override
    public TokenPayload extractPayload(String token) {

        String username = extractClaim(token, Claims::getSubject);

        String roleString = extractClaim(token,
                claims -> claims.get("role", String.class)
        );

        String userIdString = extractClaim(token,
                claims -> claims.get("userId", String.class)
        );

        String accountStatus = extractClaim(token,
                claims -> claims.get("status", String.class)
        );

        return new TokenPayload(
                UUID.fromString(userIdString),
                username,
                // Delete string ROLE_ from the claim
                Role.valueOf(roleString.replace("ROLE_", "")),
                UserAccountStatus.valueOf(accountStatus)
        );
    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        boolean validUsername = extractPayload(token).username()
                .equals(userDetails.getUsername());

        // If the token has expired, or it is in the blacklist
        boolean tokenExpired = isTokenExpired(token);

        return validUsername && !tokenExpired;
    }

    @Override
    public String extractAuthToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    @Override
    public Duration tokenTtl(String token) {
        return Duration.between(
                new Date(System.currentTimeMillis()).toInstant(),
                extractExpiration(token).toInstant()
        );
    }

    /**
     * Extracts from the token the claim indicated in claimResolver
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }


    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getKey())
                .build()
                .parseSignedClaims(token)  // Verify the signature of the token
                .getPayload();
    }

    // Verifies token expiration
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date(System.currentTimeMillis()));
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
