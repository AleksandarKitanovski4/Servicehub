package com.service.servicehub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.servicehub.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests that start the full Spring Boot application context.
 * - Uses @SpringBootTest to load the whole app (security, controllers, services, repositories).
 * - Uses MockMvc to call real HTTP endpoints without starting an external server.
 * - Uses an in-memory H2 database to keep tests isolated and fast.
 * - Disables Flyway and uses create-drop so schema is created for the test and dropped after.
 * - Provides jwt.secret and jwt.expiration for JwtUtil initialization.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",

        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",

        "jwt.secret=12345678901234567890123456789012",
        "jwt.expiration=3600000"
})
@AutoConfigureMockMvc
public class IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Simple login request payload used only inside these integration tests.
     * - Matches the JSON shape expected by /api/auth/login (email + password).
     */
    static class LoginRequest {
        public String email;
        public String password;

        /**
         * Creates a LoginRequest with email and password.
         */
        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    /**
     * Verifies that:
     * - Registering a user works (201)
     * - Logging in with correct credentials returns 200 and a non-empty token field
     */
    @Test
    void testLoginReturnsToken() throws Exception {
        String email = "alice1@b.com";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserDto(email, "Password123", "Alice", "+10000000000", "CLIENT")
                        )))
                .andExpect(status().isCreated());

        var login = new LoginRequest(email, "Password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    /**
     * Verifies that protected endpoints can be accessed with a valid Bearer token.
     * Flow:
     * - Register a user
     * - Login to receive token
     * - Call GET /api/services with Authorization: Bearer <token>
     * - Expect 200 OK
     */
    @Test
    void testAccessServiceWithToken() throws Exception {
        String email = "alice2@b.com";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserDto(email, "Password123", "Alice", "+10000000000", "CLIENT")
                        )))
                .andExpect(status().isCreated());

        var login = new LoginRequest(email, "Password123");

        String token = objectMapper.readTree(
                mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(login)))
                        .andReturn().getResponse().getContentAsString()
        ).get("token").asText();

        mockMvc.perform(get("/api/services")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    /**
     * Verifies that calling a protected endpoint without a token returns 401 Unauthorized.
     */
    @Test
    void testServicesUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/services"))
                .andExpect(status().isUnauthorized());
    }
}