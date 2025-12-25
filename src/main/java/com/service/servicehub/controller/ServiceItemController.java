package com.service.servicehub.controller;

import com.service.servicehub.dto.ServiceItemRequestDto;
import com.service.servicehub.dto.ServiceItemResponseDto;
import com.service.servicehub.service.ServiceItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for ServiceItem endpoints under /api/services.
 * - Uses DTOs instead of exposing entities directly.
 * - Validates request bodies with @Valid.
 * - Supports pagination via Pageable on GET /api/services.
 * - Delegates all business logic to ServiceItemService.
 */
@RestController
@RequestMapping("/api/services")
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    /**
     * Creates the controller with required dependency.
     * - ServiceItemService contains the business logic for CRUD operations.
     */
    public ServiceItemController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    /**
     * Returns a paged list of service items.
     * - Pageable is automatically populated from query params (page, size, sort).
     * - Returns Page<ServiceItemResponseDto> so the response includes pagination metadata.
     */
    @GetMapping
    public Page<ServiceItemResponseDto> getAll(Pageable pageable) {
        return serviceItemService.findAll(pageable);
    }

    /**
     * Returns a single service item by id.
     * - id is a UUID taken from the URL path.
     * - ServiceItemService is responsible for not-found handling.
     */
    @GetMapping("/{id}")
    public ServiceItemResponseDto getById(@PathVariable UUID id) {
        return serviceItemService.findById(id);
    }

    /**
     * Creates a new service item.
     * - Validates request body using @Valid (constraints come from ServiceItemRequestDto).
     * - Returns HTTP 201 and the created item as ServiceItemResponseDto.
     */
    @PostMapping
    public ResponseEntity<ServiceItemResponseDto> create(@Valid @RequestBody ServiceItemRequestDto request) {
        ServiceItemResponseDto created = serviceItemService.create(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Updates an existing service item by id.
     * - Validates request body using @Valid.
     * - Returns the updated item as ServiceItemResponseDto.
     */
    @PutMapping("/{id}")
    public ServiceItemResponseDto update(@PathVariable UUID id,
                                         @Valid @RequestBody ServiceItemRequestDto request) {
        return serviceItemService.update(id, request);
    }

    /**
     * Deletes a service item by id.
     * - Delegates delete logic to ServiceItemService.
     * - Returns HTTP 204 No Content on success.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        serviceItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
