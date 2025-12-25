package com.service.servicehub.config;

import com.service.servicehub.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.JwtParserBuilder;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;

import java.security.Key;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JwtAuthenticationFilter.
 * - Uses Mockito to mock JwtUtil and the servlet filter chain.
 * - Verifies when the filter should skip processing, and when it should set Authentication.
 * - Uses static mocking for Jwts.parserBuilder() to control JWT parsing behavior.
 */
class JwtAuthenticationFilterTest {

    private JwtAuthenticationFilter filter;
    private JwtUtil jwtUtil;

    private MockedStatic<Jwts> jwtsStatic;

    /**
     * Runs before each test.
     * - Creates mocked JwtUtil.
     * - Creates JwtAuthenticationFilter with the mocked JwtUtil.
     * - Clears SecurityContext to ensure tests start from a clean state.
     */
    @BeforeEach
    void setUp() {
        jwtUtil = Mockito.mock(JwtUtil.class);
        filter = new JwtAuthenticationFilter(jwtUtil);
        SecurityContextHolder.clearContext();
    }

    /**
     * Runs after each test.
     * - Closes the static Jwts mock if it was created (prevents leakage to other tests).
     * - Clears SecurityContext again to avoid cross-test contamination.
     */
    @AfterEach
    void tearDown() {
        if (jwtsStatic != null) {
            jwtsStatic.close();
            jwtsStatic = null;
        }
        SecurityContextHolder.clearContext();
    }

    /**
     * Verifies the filter skips JWT handling for auth endpoints:
     * - POST /api/auth/register
     * - POST /api/auth/login
     * Expected:
     * - filterChain.doFilter(...) is called
     * - JwtUtil is never used
     */
    @Test
    void shouldSkipFilterForRegisterAndLoginPaths() throws Exception {
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        MockHttpServletRequest registerReq = new MockHttpServletRequest("POST", "/api/auth/register");
        filter.doFilterInternal(registerReq, response, chain);

        MockHttpServletRequest loginReq = new MockHttpServletRequest("POST", "/api/auth/login");
        filter.doFilterInternal(loginReq, response, chain);

        verify(chain, times(2)).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        verifyNoInteractions(jwtUtil);
    }

    /**
     * Verifies the filter skips when Authorization header is missing.
     * Expected:
     * - filterChain.doFilter(...) is called
     * - JwtUtil is never used
     */
    @Test
    void shouldSkipFilterWhenNoAuthHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/services");
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        verifyNoInteractions(jwtUtil);
    }

    /**
     * Verifies the filter skips when Authorization header is present but not Bearer.
     * Expected:
     * - filterChain.doFilter(...) is called
     * - JwtUtil is never used
     */
    @Test
    void shouldSkipFilterWhenAuthHeaderNotBearer() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/services");
        request.addHeader("Authorization", "Basic abc");
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        verifyNoInteractions(jwtUtil);
    }

    /**
     * Verifies the filter does not set Authentication when extracted email is null.
     * Expected:
     * - SecurityContext remains empty
     * - Only extractUsername(...) is called
     */
    @Test
    void shouldNotSetAuthenticationWhenEmailNull() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/services");
        request.addHeader("Authorization", "Bearer sometoken");
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        given(jwtUtil.extractUsername("sometoken")).willReturn(null);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        assert SecurityContextHolder.getContext().getAuthentication() == null;
        verify(jwtUtil).extractUsername("sometoken");
        verifyNoMoreInteractions(jwtUtil);
    }

    /**
     * Verifies the filter does not set Authentication when token is invalid.
     * Expected:
     * - SecurityContext remains empty
     * - extractUsername(...) is called
     * - isTokenValid(...) is called and returns false
     */
    @Test
    void shouldNotSetAuthenticationWhenInvalidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/services");
        request.addHeader("Authorization", "Bearer invalid.token");
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        given(jwtUtil.extractUsername("invalid.token")).willReturn("test@example.com");
        given(jwtUtil.isTokenValid("invalid.token")).willReturn(false);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        assert SecurityContextHolder.getContext().getAuthentication() == null;

        verify(jwtUtil).extractUsername("invalid.token");
        verify(jwtUtil).isTokenValid("invalid.token");
        verifyNoMoreInteractions(jwtUtil);
    }

    /**
     * Verifies the filter sets Authentication when token is valid.
     * Expected:
     * - SecurityContext contains an Authentication object after filtering
     * - JWT parsing returns a role claim used to create GrantedAuthority
     */
    @Test
    void shouldSetAuthenticationWhenValidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/services");
        request.addHeader("Authorization", "Bearer valid.token");
        HttpServletResponse response = Mockito.mock(HttpServletResponse.class);
        FilterChain chain = Mockito.mock(FilterChain.class);

        given(jwtUtil.extractUsername("valid.token")).willReturn("test@example.com");
        given(jwtUtil.isTokenValid("valid.token")).willReturn(true);

        Claims claims = Mockito.mock(Claims.class);
        given(claims.get("role", String.class)).willReturn("CLIENT");

        mockStaticJwtsParser(claims);

        filter.doFilterInternal(request, response, chain);

        verify(chain).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
        assert SecurityContextHolder.getContext().getAuthentication() != null;

        verify(jwtUtil).extractUsername("valid.token");
        verify(jwtUtil).isTokenValid("valid.token");
    }

    /**
     * Mocks the static JWT parsing flow used inside JwtAuthenticationFilter:
     * - Jwts.parserBuilder()
     * - builder.setSigningKey(...)
     * - builder.build()
     * - parser.parseClaimsJws(token)
     * - jws.getBody() -> Claims
     *
     * This allows the test to control the role claim returned by parsing.
     */
    private void mockStaticJwtsParser(Claims claims) {
        jwtsStatic = Mockito.mockStatic(Jwts.class);

        JwtParserBuilder parserBuilder = Mockito.mock(JwtParserBuilder.class);
        JwtParser parser = Mockito.mock(JwtParser.class);

        @SuppressWarnings("unchecked")
        Jws<Claims> jws = Mockito.mock(Jws.class);

        jwtsStatic.when(Jwts::parserBuilder).thenReturn(parserBuilder);

        Key key = Mockito.mock(Key.class);
        given(jwtUtil.getKey()).willReturn(key);

        given(parserBuilder.setSigningKey(any(Key.class))).willReturn(parserBuilder);
        given(parserBuilder.build()).willReturn(parser);
        given(parser.parseClaimsJws(anyString())).willReturn(jws);
        given(jws.getBody()).willReturn(claims);
    }
}
