package com.service.servicehub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.servicehub.config.JwtAuthenticationFilter;
import com.service.servicehub.dto.LoginDto;
import com.service.servicehub.dto.UserDto;
import com.service.servicehub.service.AuthService;
import com.service.servicehub.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * WebMvcTest for AuthController (HTTP layer only).
 * - Loads only the controller slice (no full Spring Boot context).
 * - Uses MockMvc to test request/response JSON and status codes.
 * - Mocks AuthService and JWT-related beans so the controller can start without security wiring.
 * - addFilters = false disables Spring Security filters for these tests.
 */
@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtUtil jwtUtil;

    /**
     * Tests POST /api/auth/register.
     * - Sends JSON UserDto.
     * - Expects HTTP 201 and {"message":"User registered successfully"}.
     * - Verifies AuthService.register(...) is called.
     */
    @Test
    void shouldRegisterUserWhenValidInput() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setEmail("test@example.com");
        userDto.setPassword("password123");
        userDto.setFullName("Test User");
        userDto.setPhone("1234567890");
        userDto.setRole("CLIENT");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully"));

        then(authService).should().register(any(UserDto.class));
    }

    /**
     * Tests POST /api/auth/login.
     * - Mocks AuthService.login(...) to return a token string.
     * - Sends JSON LoginDto.
     * - Expects HTTP 200 and {"token":"mock-token"}.
     * - Verifies AuthService.login(...) is called.
     */
    @Test
    void shouldLoginUserAndReturnToken() throws Exception {
        LoginDto loginDto = new LoginDto();
        loginDto.setEmail("test@example.com");
        loginDto.setPassword("password123");

        given(authService.login(any(LoginDto.class))).willReturn("mock-token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-token"));

        then(authService).should().login(any(LoginDto.class));
    }

    /**
     * Tests GET /api/auth/test.
     * - Calls the endpoint.
     * - Expects HTTP 200 and {"status":"I'm alive"}.
     */
    @Test
    void shouldReturnOkForTestEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("I'm alive"));
    }

    /**
     * Tests GET /api/auth/admin with ADMIN role.
     * - Uses @WithMockUser to simulate an authenticated user with roles=ADMIN.
     * - Expects HTTP 200 and {"message":"Hello Admin"}.
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnOkForAdminEndpointWhenAdmin() throws Exception {
        mockMvc.perform(get("/api/auth/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Admin"));
    }

    /**
     * Tests GET /api/auth/client with CLIENT role.
     * - Uses @WithMockUser to simulate an authenticated user with roles=CLIENT.
     * - Expects HTTP 200 and {"message":"Hello Client"}.
     */
    @Test
    @WithMockUser(roles = "CLIENT")
    void shouldReturnOkForClientEndpointWhenClient() throws Exception {
        mockMvc.perform(get("/api/auth/client"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Client"));
    }

    /**
     * Tests GET /api/auth/provider with PROVIDER role.
     * - Uses @WithMockUser to simulate an authenticated user with roles=PROVIDER.
     * - Expects HTTP 200 and {"message":"Hello Provider"}.
     */
    @Test
    @WithMockUser(roles = "PROVIDER")
    void shouldReturnOkForProviderEndpointWhenProvider() throws Exception {
        mockMvc.perform(get("/api/auth/provider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Provider"));
    }
}
