package com.service.servicehub.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for JwtUtil.
 * - Uses ReflectionTestUtils to set @Value fields (secret, expiration) without starting Spring.
 * - Calls init() to build the signing key before generating/parsing tokens.
 * - Verifies token generation, validation, expiration behavior, and configuration validation.
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    /**
     * Creates a fresh JwtUtil before each test.
     * - Injects secret and expiration using reflection (simulates Spring @Value injection).
     * - Calls init() so the signing key is created and ready for use.
     */
    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "MySuperSecretKeyForJwtTest12345678901234567890");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 1000L * 60 * 60);
        jwtUtil.init();
    }

    /**
     * Verifies a generated token is valid and the subject can be extracted.
     * - generateToken(...) creates a signed token with subject=email.
     * - isTokenValid(...) should return true for a freshly generated token.
     * - extractUsername(...) should return the same subject used during creation.
     */
    @Test
    void shouldGenerateAndValidateToken() {
        String token = jwtUtil.generateToken("user@example.com", "CLIENT");
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("user@example.com");
    }

    /**
     * Verifies invalid token strings are rejected.
     * - isTokenValid(...) should return false for malformed/invalid token input.
     */
    @Test
    void shouldReturnFalseForInvalidToken() {
        assertThat(jwtUtil.isTokenValid("invalid.token.here")).isFalse();
    }

    /**
     * Verifies an expired token is rejected.
     * - Sets expiration to 1 ms to force immediate expiry.
     * - Sleeps briefly so current time passes the expiration time.
     * - isTokenValid(...) should return false for expired tokens.
     */
    @Test
    void shouldReturnFalseForExpiredToken() throws InterruptedException {
        ReflectionTestUtils.setField(jwtUtil, "expiration", 1L);
        String token = jwtUtil.generateToken("user@example.com", "CLIENT");
        Thread.sleep(5);
        assertThat(jwtUtil.isTokenValid(token)).isFalse();
    }

    /**
     * Verifies init() fails fast when the secret is missing.
     * - Empty secret should cause IllegalStateException with clear message.
     */
    @Test
    void shouldThrowWhenSecretMissing() {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secret", "");
        assertThatThrownBy(util::init)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT secret key is not configured");
    }
}
