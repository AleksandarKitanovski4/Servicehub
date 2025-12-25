package com.service.servicehub.config;

import com.service.servicehub.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for the application.
 * - Defines the JWT authentication filter bean.
 * - Configures HTTP security rules (public endpoints, role-protected endpoints, and authenticated access).
 * - Sets stateless session policy because authentication is done via JWT per request.
 * - Registers JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter in the filter chain.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Creates JwtAuthenticationFilter bean.
     * - JwtUtil is injected and used by the filter for token parsing/validation.
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil) {
        return new JwtAuthenticationFilter(jwtUtil);
    }

    /**
     * Configures the main Spring Security filter chain.
     *
     * Key settings:
     * - CSRF disabled (typical for stateless REST APIs).
     * - SessionCreationPolicy.STATELESS (no HTTP session is created or used).
     * - Authorization rules:
     *   - Public: POST /api/auth/register, POST /api/auth/login
     *   - Public: GET /api/auth/test
     *   - Role based:
     *     - /api/auth/admin/** requires ADMIN
     *     - /api/auth/provider/** requires PROVIDER
     *     - /api/auth/client/** requires CLIENT
     *   - Any other request must be authenticated.
     * - Adds JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter so JWT is processed early.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/test").permitAll()
                        .requestMatchers("/api/auth/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/auth/provider/**").hasRole("PROVIDER")
                        .requestMatchers("/api/auth/client/**").hasRole("CLIENT")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
