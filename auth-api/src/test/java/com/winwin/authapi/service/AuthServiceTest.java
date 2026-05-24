package com.winwin.authapi.service;

import com.winwin.authapi.dto.LoginRequest;
import com.winwin.authapi.dto.LoginResponse;
import com.winwin.authapi.dto.RegisterRequest;
import com.winwin.authapi.entity.User;
import com.winwin.authapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_withNewEmail_shouldSaveUser() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("$2a$hashed");

        authService.register(new RegisterRequest("test@test.com", "pass123"));

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldNotSavePlainTextPassword() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("$2a$hashed");

        authService.register(new RegisterRequest("test@test.com", "pass123"));

        verify(userRepository).save(argThat(user ->
                !user.getPasswordHash().equals("pass123") &&
                        user.getPasswordHash().equals("$2a$hashed")
        ));
    }

    @Test
    void register_withExistingEmail_shouldThrow409() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("test@test.com", "pass123")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_withCorrectCredentials_shouldReturnToken() {
        User user = buildUser("test@test.com", "$2a$hashed");

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass123", "$2a$hashed")).thenReturn(true);
        when(jwtService.generateToken(user.getId(), user.getEmail())).thenReturn("jwt-token");

        LoginResponse response = authService.login(new LoginRequest("test@test.com", "pass123"));

        assertThat(response.token()).isEqualTo("jwt-token");
    }

    @Test
    void login_withUnknownEmail_shouldThrow401() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("unknown@test.com", "pass123")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void login_withWrongPassword_shouldThrow401() {
        User user = buildUser("test@test.com", "$2a$hashed");

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "$2a$hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("test@test.com", "wrongpassword")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    private User buildUser(String email, String passwordHash) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        return user;
    }
}
