package com.example.secureemployeeapi.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String TEST_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void generatesSignedTokenAndExtractsSubject() {
        JwtService jwtService = serviceAt(Clock.fixed(NOW, ZoneOffset.UTC));

        String token = jwtService.generateToken("asha");

        assertEquals("asha", jwtService.extractUsername(token));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService issuer = serviceAt(Clock.fixed(NOW, ZoneOffset.UTC));
        String token = issuer.generateToken("asha");
        JwtService afterExpiry = serviceAt(Clock.fixed(NOW.plusSeconds(901), ZoneOffset.UTC));

        assertThrows(ExpiredJwtException.class, () -> afterExpiry.extractUsername(token));
    }

    @Test
    void rejectsMalformedOrInvalidToken() {
        JwtService jwtService = serviceAt(Clock.fixed(NOW, ZoneOffset.UTC));

        assertThrows(JwtException.class, () -> jwtService.extractUsername("not.a.jwt"));
    }

    @Test
    void rejectsExpirationShorterThanOneSecond() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService(TEST_SECRET, 999, Clock.fixed(NOW, ZoneOffset.UTC)));
    }

    private JwtService serviceAt(Clock clock) {
        return new JwtService(TEST_SECRET, 900_000, clock);
    }
}
