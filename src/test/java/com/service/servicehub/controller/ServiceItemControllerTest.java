package com.service.servicehub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.service.servicehub.config.JwtAuthenticationFilter;
import com.service.servicehub.dto.ServiceItemRequestDto;
import com.service.servicehub.dto.ServiceItemResponseDto;
import com.service.servicehub.service.ServiceItemService;
import com.service.servicehub.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the ServiceItemController HTTP layer only.
 * - Uses @WebMvcTest to load only MVC components for this controller.
 * - Uses MockMvc to send HTTP requests and assert status + JSON response.
 * - Mocks ServiceItemService so we control behavior without hitting DB/business logic.
 * - addFilters = false disables security filters for these controller tests.
 */
@WebMvcTest(controllers = ServiceItemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ServiceItemControllerTest {

    @Autowired
    private org.springframework.test.web.servlet.MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ServiceItemService serviceItemService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private UUID id;
    private ServiceItemRequestDto requestDto;
    private ServiceItemResponseDto responseDto;

    /**
     * Prepares common test data before each test:
     * - Random UUID for the resource id
     * - Request DTO (what client sends)
     * - Response DTO (what service returns)
     */
    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        requestDto = ServiceItemRequestDto.builder()
                .name("Plumbing")
                .description("Fixing pipes")
                .price(new BigDecimal("100.00"))
                .build();

        responseDto = ServiceItemResponseDto.builder()
                .id(id)
                .name("Plumbing")
                .description("Fixing pipes")
                .price(new BigDecimal("100.00"))
                .build();
    }

    /**
     * POST /api/services
     * - Mocks service to return a created DTO
     * - Sends request JSON
     * - Expects 201 Created and basic fields in the response JSON
     */
    @Test
    void shouldCreateServiceItemWhenValidInput() throws Exception {
        given(serviceItemService.create(any(ServiceItemRequestDto.class))).willReturn(responseDto);

        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(id.toString())))
                .andExpect(jsonPath("$.name", is("Plumbing")))
                .andExpect(jsonPath("$.description", is("Fixing pipes")))
                .andExpect(jsonPath("$.price", is(100.00)));
    }

    /**
     * GET /api/services?page=0&size=10
     * - Mocks service to return a Page with one element
     * - Expects 200 OK and "content" array size 1
     * - Checks the first item's basic fields
     */
    @Test
    void shouldGetAllServiceItems() throws Exception {
        Page<ServiceItemResponseDto> page = new PageImpl<>(
                List.of(responseDto),
                PageRequest.of(0, 10),
                1
        );

        given(serviceItemService.findAll(any(Pageable.class))).willReturn(page);

        mockMvc.perform(get("/api/services?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is(id.toString())))
                .andExpect(jsonPath("$.content[0].name", is("Plumbing")));
    }

    /**
     * GET /api/services/{id}
     * - Mocks service to return a DTO for the given id
     * - Expects 200 OK and correct id + name in JSON
     */
    @Test
    void shouldGetServiceItemByIdWhenExists() throws Exception {
        given(serviceItemService.findById(id)).willReturn(responseDto);

        mockMvc.perform(get("/api/services/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())))
                .andExpect(jsonPath("$.name", is("Plumbing")));
    }

    /**
     * GET /api/services/{id} with missing resource
     * - Mocks service to throw ResponseStatusException(404)
     * - Expects 404 Not Found
     */
    @Test
    void shouldReturnNotFoundWhenGetByIdWithInvalidId() throws Exception {
        UUID invalidId = UUID.randomUUID();
        given(serviceItemService.findById(invalidId))
                .willThrow(new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/services/{id}", invalidId))
                .andExpect(status().isNotFound());
    }

    /**
     * PUT /api/services/{id}
     * - Mocks service to return an updated DTO
     * - Sends update request JSON
     * - Expects 200 OK and updated fields in JSON
     */
    @Test
    void shouldUpdateServiceItemWhenValidInput() throws Exception {
        ServiceItemRequestDto updateDto = ServiceItemRequestDto.builder()
                .name("Plumbing Updated")
                .description("Fixing pipes updated")
                .price(new BigDecimal("150.00"))
                .build();

        ServiceItemResponseDto updated = ServiceItemResponseDto.builder()
                .id(id)
                .name("Plumbing Updated")
                .description("Fixing pipes updated")
                .price(new BigDecimal("150.00"))
                .build();

        given(serviceItemService.update(eq(id), any(ServiceItemRequestDto.class))).willReturn(updated);

        mockMvc.perform(put("/api/services/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())))
                .andExpect(jsonPath("$.name", is("Plumbing Updated")))
                .andExpect(jsonPath("$.price", is(150.00)));
    }

    /**
     * DELETE /api/services/{id}
     * - Expects 204 No Content
     * - Verifies service.delete(id) was called
     */
    @Test
    void shouldDeleteServiceItemWhenExists() throws Exception {
        mockMvc.perform(delete("/api/services/{id}", id))
                .andExpect(status().isNoContent());

        then(serviceItemService).should().delete(id);
    }
}
