package com.service.servicehub.util;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * JWT utility component used for token creation and validation.
 * - Reads jwt.secret and jwt.expiration from Spring configuration.
 * - Builds a signing Key once at startup and reuses it for all token operations.
 * - Provides helper methods for generate, parse (extract subject), and validate.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    @Getter
    private Key key;

    /**
     * Initializes the signing key after Spring injects configuration values.
     * - Ensures jwt.secret is present and not empty.
     * - Ensures jwt.secret has a minimum length suitable for HS256.
     * - Creates HMAC SHA key once and stores it in the "key" field.
     * - Throws IllegalStateException early if configuration is incorrect (fail fast).
     */
    @PostConstruct
    public void init() {
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException("JWT secret key is not configured");
        }

        byte[] secretBytes = secret.trim().getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("JWT secret key is too short for HS256 (min 32 bytes)");
        }

        this.key = Keys.hmacShaKeyFor(secretBytes);
    }

    /**
     * Generates a JWT token.
     * - subject: email (used as the user identifier)
     * - claim: role
     * - timestamps: issuedAt + expiration
     * - signs token using HS256 with the configured signing key
     */
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the subject (username/email) from the token.
     * - Parses the token and verifies the signature using the signing key.
     * - Throws an exception if the token is invalid or expired.
     */
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Validates token signature and structure.
     * - Parses the token using the signing key.
     * - Returns true if parsing succeeds.
     * - Returns false if token is invalid, malformed, expired, or empty.
     */
    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
