package com.example.authservice.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.example.authservice.config.JwtProperties;
import com.example.authservice.user.UserAccount;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

class JwtServiceTest {

    private static final String SECRET = "bXktdGVzdC1zZWNyZXQta2V5LWZvci1qd3QtMzItYnl0ZXMhIQ==";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties("patient-management-system", SECRET, 60);
        SecretKey secretKey = new SecretKeySpec(Base64.getDecoder().decode(SECRET), "HmacSHA256");
        JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
        JwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        jwtService = new JwtService(jwtEncoder, jwtDecoder, properties);
    }

    @Test
    void generateTokenCanBeValidated() {
        UserAccount user = new UserAccount("Aarav Mehta", "aarav@example.com", "hash");
        user.setEmail("aarav@example.com");

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.getExpirationTime(token)).isNotNull();
    }
}
