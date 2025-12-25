package com.service.servicehub.service;

import com.service.servicehub.dto.LoginDto;
import com.service.servicehub.dto.UserDto;
import com.service.servicehub.exception.AuthenticationException;
import com.service.servicehub.exception.BadRequestException;
import com.service.servicehub.exception.ConflictException;
import com.service.servicehub.model.User;
import com.service.servicehub.repository.UserJpaRepository;
import com.service.servicehub.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService handles user registration and login.
 *
 * How it works:
 * - Registration: validates input, checks if email exists, hashes password with BCrypt, saves via JPA repository.
 * - Login: loads user by email, verifies password hash, returns a JWT token on success.
 *
 * Important:
 * - This service now uses ONLY Spring Data JPA (UserJpaRepository) as the single source of truth for users.
 * - We do NOT manually set id/createdAt, because the User entity already has @GeneratedValue and @PrePersist.
 *
 * Notes:
 * - Throws custom exceptions so the API can return correct HTTP status codes via GlobalExceptionHandler.
 * - JWT token generation is delegated to JwtUtil (subject=email + role claim).
 */
@Service
public class AuthService {

    private final UserJpaRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Creates the service with required dependencies.
     * BCryptPasswordEncoder is used to hash passwords and verify hashes on login.
     *
     * Notes:
     * - Password encoder is created once and reused for all requests handled by this service bean.
     */
    public AuthService(UserJpaRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Registers a new user.
     *
     * Flow:
     * 1) Validate domain rules (email format, password length, allowed roles)
     * 2) Check uniqueness by email (409 if already exists)
     * 3) Hash the password (BCrypt)
     * 4) Save with JPA (id + createdAt are handled by the entity/JPA)
     *
     * Transaction:
     * - @Transactional ensures the save is executed as one atomic unit of work.
     */
    @Transactional
    public void register(UserDto userDto) {
        validateRegister(userDto);

        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new ConflictException("Email already registered");
        }

        User user = User.builder()
                .email(userDto.getEmail())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .fullName(userDto.getFullName())
                .phone(userDto.getPhone())
                .role(userDto.getRole())
                .build();

        userRepository.save(user);
    }

    /**
     * Logs a user in.
     *
     * Flow:
     * 1) Load user by email (401 if not found)
     * 2) Verify password using BCrypt hash (401 if mismatch)
     * 3) Generate and return JWT token (contains subject=email and role claim)
     *
     * Notes:
     * - Returns the same generic message on failures to avoid exposing which field is wrong.
     */
    public String login(LoginDto loginDto) {
        User user = userRepository.findByEmail(loginDto.getEmail())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
            throw new AuthenticationException("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole());
    }

    /**
     * Small domain-level validations kept in the service layer so the rules still apply
     * even if this service is called outside the controller.
     *
     * Validation rules:
     * - Email must match a basic email regex
     * - Password must be at least 8 characters
     * - Role must be one of: CLIENT, PROVIDER, ADMIN
     *
     * On failure:
     * - Throws BadRequestException (HTTP 400).
     */
    private void validateRegister(UserDto userDto) {
        if (userDto.getEmail() == null || !userDto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new BadRequestException("Invalid email format");
        }

        if (userDto.getPassword() == null || userDto.getPassword().length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters long");
        }

        if (userDto.getRole() == null || !userDto.getRole().matches("^(CLIENT|PROVIDER|ADMIN)$")) {
            throw new BadRequestException("Invalid role. Must be one of: CLIENT, PROVIDER, ADMIN");
        }
    }
}
