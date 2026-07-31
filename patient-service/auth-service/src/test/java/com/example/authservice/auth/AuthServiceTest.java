package com.example.authservice.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.authservice.auth.dto.AuthResponse;
import com.example.authservice.auth.dto.LoginRequest;
import com.example.authservice.auth.dto.RegisterRequest;
import com.example.authservice.jwt.JwtService;
import com.example.authservice.shared.DuplicateResourceException;
import com.example.authservice.shared.InvalidCredentialsException;
import com.example.authservice.user.UserAccount;
import com.example.authservice.user.UserAccountRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private JwtService jwtService;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userAccountRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("Aarav Mehta", "aarav@example.com", "password123");
        UserAccount savedUser = new UserAccount("Aarav Mehta", "aarav@example.com", passwordEncoder.encode("password123"));

        given(userAccountRepository.existsByEmail("aarav@example.com")).willReturn(false);
        given(userAccountRepository.save(any(UserAccount.class))).willReturn(savedUser);
        given(jwtService.generateToken(savedUser)).willReturn("token-123");
        given(jwtService.getExpirationTime("token-123")).willReturn(Instant.parse("2026-07-22T10:00:00Z"));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("aarav@example.com");
        assertThat(passwordEncoder.matches("password123", captor.getValue().getPasswordHash())).isTrue();
        assertThat(response.accessToken()).isEqualTo("token-123");
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        given(userAccountRepository.existsByEmail("aarav@example.com")).willReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> authService.register(new RegisterRequest("Aarav Mehta", "aarav@example.com", "password123")));
    }

    @Test
    void loginRejectsInvalidPassword() {
        UserAccount user = new UserAccount("Aarav Mehta", "aarav@example.com", passwordEncoder.encode("password123"));
        given(userAccountRepository.findByEmail("aarav@example.com")).willReturn(Optional.of(user));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("aarav@example.com", "wrong-password")));
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        UserAccount user = new UserAccount("Aarav Mehta", "aarav@example.com", passwordEncoder.encode("password123"));
        given(userAccountRepository.findByEmail("aarav@example.com")).willReturn(Optional.of(user));
        given(jwtService.generateToken(user)).willReturn("token-456");
        given(jwtService.getExpirationTime("token-456")).willReturn(Instant.parse("2026-07-22T10:00:00Z"));

        AuthResponse response = authService.login(new LoginRequest("aarav@example.com", "password123"));

        assertThat(response.accessToken()).isEqualTo("token-456");
        assertThat(response.email()).isEqualTo("aarav@example.com");
        assertThat(response.name()).isEqualTo("Aarav Mehta");
    }
}
