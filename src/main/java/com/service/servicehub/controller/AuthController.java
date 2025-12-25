package com.service.servicehub.controller;

import com.service.servicehub.dto.LoginDto;
import com.service.servicehub.dto.UserDto;
import com.service.servicehub.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication controller for /api/auth endpoints.
 * - Exposes register and login endpoints.
 * - Provides role-protected demo endpoints (admin/client/provider).
 * - Provides a simple public test endpoint.
 * - Uses AuthService for the actual auth logic (registration + login).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Creates the controller with required dependency.
     * - AuthService contains the business logic for register/login.
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user.
     * - Validates request body using @Valid (constraints come from UserDto).
     * - Delegates the registration process to AuthService.
     * - Returns HTTP 201 with a simple JSON message on success.
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody UserDto userDto) {
        authService.register(userDto);
        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Logs in a user.
     * - Validates request body using @Valid (constraints come from LoginDto).
     * - Delegates authentication to AuthService.
     * - Returns JWT token in a JSON response when login is successful.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginDto loginDto) {
        String token = authService.login(loginDto);
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    /**
     * Demo endpoint accessible only to ADMIN role.
     * - @PreAuthorize checks Spring Security authorities (ROLE_ADMIN).
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<Map<String, String>> adminOnly() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello Admin");
        return ResponseEntity.ok(response);
    }

    /**
     * Demo endpoint accessible only to CLIENT role.
     * - @PreAuthorize checks Spring Security authorities (ROLE_CLIENT).
     */
    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/client")
    public ResponseEntity<Map<String, String>> clientOnly() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello Client");
        return ResponseEntity.ok(response);
    }

    /**
     * Demo endpoint accessible only to PROVIDER role.
     * - @PreAuthorize checks Spring Security authorities (ROLE_PROVIDER).
     */
    @PreAuthorize("hasRole('PROVIDER')")
    @GetMapping("/provider")
    public ResponseEntity<Map<String, String>> providerOnly() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello Provider");
        return ResponseEntity.ok(response);
    }

    /**
     * Simple public endpoint used as a quick health check.
     * - Returns HTTP 200 with a small JSON payload.
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "I'm alive");
        return ResponseEntity.ok(response);
    }
}
