package com.service.servicehub.config;

import com.service.servicehub.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT authentication filter that runs once per request.
 * - Skips JWT handling for /api/auth/register and /api/auth/login (public endpoints).
 * - For other requests, checks Authorization header for "Bearer <token>".
 * - If token is valid, extracts subject (email) and role, then sets Authentication in SecurityContext.
 * - Does not log sensitive token values (only safe debug info).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;

    /**
     * Creates the filter with required dependency.
     * - JwtUtil is used to extract username, validate token, and provide the signing key.
     */
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Main filter execution for each request.
     * - Reads path and Authorization header.
     * - Skips auth endpoints.
     * - If no Bearer token, continues without authentication.
     * - If token exists and SecurityContext is empty:
     *   - validates token
     *   - parses claims to read role
     *   - builds Authentication (email + ROLE_<role>) and stores it in SecurityContext
     * - Always continues the filter chain.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String path = request.getRequestURI();
        final String authHeader = request.getHeader("Authorization");

        if (log.isDebugEnabled()) {
            log.debug("JwtAuthenticationFilter executing on path={}", path);
        }

        if (path.equals("/api/auth/register") || path.equals("/api/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        String email = jwtUtil.extractUsername(token);

        if (log.isDebugEnabled()) {
            log.debug("JWT subject extracted for path={}, subjectPresent={}", path, email != null);
        }

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.isTokenValid(token)) {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(jwtUtil.getKey())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                String role = claims.get("role", String.class);
                List<GrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority("ROLE_" + role));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(email, null, authorities);

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                if (log.isDebugEnabled()) {
                    log.debug("Authentication set for subject={}, authorities={}", email, authorities);
                }
            } else {
                if (log.isDebugEnabled()) {
                    log.debug("JWT token invalid for path={}", path);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
