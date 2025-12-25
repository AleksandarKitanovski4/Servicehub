package com.service.servicehub.service;

import com.service.servicehub.dto.LoginDto;
import com.service.servicehub.dto.UserDto;
import com.service.servicehub.exception.AuthenticationException;
import com.service.servicehub.exception.ConflictException;
import com.service.servicehub.model.User;
import com.service.servicehub.repository.UserJpaRepository;
import com.service.servicehub.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for AuthService using Mockito.
 * - Mocks UserJpaRepository and JwtUtil
 * - Focuses on register/login happy path and error paths (ConflictException, AuthenticationException)
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserJpaRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    /**
     * Verifies that a new user is saved via JPA when email is not taken.
     * Note: id/createdAt are normally set by JPA/entity callbacks, so we don't assert them here.
     */
    @Test
    void register_shouldRegisterUserSuccessfully() {
        UserDto userDto = new UserDto(
                "new@example.com",
                "Password123",
                "New User",
                "+38970111222",
                "CLIENT"
        );

        given(userRepository.existsByEmail("new@example.com")).willReturn(false);

        authService.register(userDto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        then(userRepository).should().save(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertEquals("new@example.com", saved.getEmail());
        assertEquals("New User", saved.getFullName());
        assertEquals("+38970111222", saved.getPhone());
        assertEquals("CLIENT", saved.getRole());

        assertNotEquals("Password123", saved.getPassword()); // should be hashed
        assertTrue(new BCryptPasswordEncoder().matches("Password123", saved.getPassword()));
    }

    /**
     * Verifies that we return HTTP 409 behavior (ConflictException) when email already exists.
     */
    @Test
    void register_shouldThrowConflictException_whenEmailAlreadyExists() {
        UserDto userDto = new UserDto(
                "existing@example.com",
                "Password123",
                "Existing User",
                "+38970111222",
                "CLIENT"
        );

        given(userRepository.existsByEmail("existing@example.com")).willReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(userDto));
        then(userRepository).should(never()).save(any(User.class));
    }

    /**
     * Verifies that login returns a JWT when credentials are correct.
     */
    @Test
    void login_shouldReturnToken_whenCredentialsValid() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = User.builder()
                .email("user@example.com")
                .password(encoder.encode("Password123"))
                .role("CLIENT")
                .build();

        LoginDto loginDto = new LoginDto();
        loginDto.setEmail("user@example.com");
        loginDto.setPassword("Password123");

        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));
        given(jwtUtil.generateToken("user@example.com", "CLIENT")).willReturn("mock-token");

        String token = authService.login(loginDto);

        assertEquals("mock-token", token);
    }

    /**
     * Verifies that login fails with 401 behavior when user is not found.
     */
    @Test
    void login_shouldThrowAuthenticationException_whenEmailNotFound() {
        LoginDto loginDto = new LoginDto();
        loginDto.setEmail("missing@example.com");
        loginDto.setPassword("Password123");

        given(userRepository.findByEmail("missing@example.com")).willReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> authService.login(loginDto));
    }

    /**
     * Verifies that login fails with 401 behavior when password does not match the stored hash.
     */
    @Test
    void login_shouldThrowAuthenticationException_whenPasswordInvalid() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = User.builder()
                .email("user@example.com")
                .password(encoder.encode("CorrectPassword"))
                .role("CLIENT")
                .build();

        LoginDto loginDto = new LoginDto();
        loginDto.setEmail("user@example.com");
        loginDto.setPassword("WrongPassword");

        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));

        assertThrows(AuthenticationException.class, () -> authService.login(loginDto));
    }
}
