package com.lil.safetagv2userservice.auth;

import com.lil.safetagv2userservice.models.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceTest {

    @Test
    void signsWithHs256EvenWhenTheSecretSupportsStrongerAlgorithms() {
        byte[] keyBytes = new byte[64];
        SecretKey verificationKey = Keys.hmacShaKeyFor(keyBytes);
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                Base64.getEncoder().encodeToString(keyBytes)
        );
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3_600_000L);

        String token = jwtService.generateToken(
                UUID.randomUUID(),
                "test@example.com",
                Role.USER
        );
        String algorithm = Jwts.parser()
                .verifyWith(verificationKey)
                .build()
                .parseSignedClaims(token)
                .getHeader()
                .getAlgorithm();

        assertEquals("HS256", algorithm);
    }
}
