package com.winwin.authapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String SECRET = "bA7nnBF6dZhCFjqa7RKAnBPP5abVYww8";
    private static final long EXPIRATION = 3600000L;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, EXPIRATION);
    }

    @Test
    void generateToken_andExtractUserId_shouldRoundtrip() {
        UUID userId = UUID.randomUUID();
        String token = jwtService.generateToken(userId, "test@test.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(userId);
    }

    @Test
    void isValid_withValidToken_shouldReturnTrue() {
        String token = jwtService.generateToken(UUID.randomUUID(), "test@test.com");
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    void isValid_withGarbageString_shouldReturnFalse() {
        assertThat(jwtService.isValid("not.a.token")).isFalse();
    }

    @Test
    void isValid_withEmptyString_shouldReturnFalse() {
        assertThat(jwtService.isValid("")).isFalse();
    }

    @Test
    void isValid_withExpiredToken_shouldReturnFalse() {
        JwtService expiredService = new JwtService(SECRET, -1000L);
        String token = expiredService.generateToken(UUID.randomUUID(), "test@test.com");
        assertThat(jwtService.isValid(token)).isFalse();
    }

    @Test
    void isValid_withTokenFromDifferentSecret_shouldReturnFalse() {
        JwtService otherService = new JwtService("anotherSecretKey1234567890123456", EXPIRATION);
        String token = otherService.generateToken(UUID.randomUUID(), "test@test.com");
        assertThat(jwtService.isValid(token)).isFalse();
    }
}
