package com.service.servicehub.service;

import com.service.servicehub.dto.ServiceItemRequestDto;
import com.service.servicehub.dto.ServiceItemResponseDto;
import com.service.servicehub.model.ServiceItem;
import com.service.servicehub.repository.ServiceItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Service layer for ServiceItem CRUD operations.
 * Responsibilities:
 * - Uses ServiceItemRepository for database access (CRUD).
 * - Maps between entity (ServiceItem) and DTOs (request/response).
 * - Throws ResponseStatusException with correct HTTP status for missing resources.
 */
@Service
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    /**
     * Creates the service with required dependency.
     * - ServiceItemRepository provides the JPA persistence operations.
     */
    public ServiceItemService(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    /**
     * Returns a paginated list of service items as response DTOs.
     * - Reads a Page<ServiceItem> from repository.
     * - Uses Page.map(...) to convert each entity into ServiceItemResponseDto.
     */
    public Page<ServiceItemResponseDto> findAll(Pageable pageable) {
        return serviceItemRepository.findAll(pageable).map(this::mapToResponseDto);
    }

    /**
     * Finds a service item by id.
     * - If not found, throws ResponseStatusException with HTTP 404.
     * - If found, maps entity to response DTO.
     */
    public ServiceItemResponseDto findById(UUID id) {
        ServiceItem serviceItem = serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service Item Not Found"));
        return mapToResponseDto(serviceItem);
    }

    /**
     * Creates a new service item.
     * - Maps request DTO to entity.
     * - Saves entity with repository.
     * - Returns the saved entity mapped to response DTO (includes generated id).
     */
    public ServiceItemResponseDto create(ServiceItemRequestDto request) {
        ServiceItem entity = mapToEntity(request);
        ServiceItem saved = serviceItemRepository.save(entity);
        return mapToResponseDto(saved);
    }

    /**
     * Updates an existing service item.
     * - Loads entity by id (404 if not found).
     * - Updates fields from request DTO.
     * - Saves the updated entity.
     * - Returns updated data as response DTO.
     */
    public ServiceItemResponseDto update(UUID id, ServiceItemRequestDto request) {
        ServiceItem existing = serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service Item Not Found"));
        updateEntity(existing, request);
        ServiceItem saved = serviceItemRepository.save(existing);
        return mapToResponseDto(saved);
    }

    /**
     * Deletes a service item by id.
     * - Checks existence first to return 404 if item is missing.
     * - If exists, deletes by id.
     */
    public void delete(UUID id) {
        if (!serviceItemRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service Item Not Found");
        }
        serviceItemRepository.deleteById(id);
    }

    /**
     * Maps ServiceItemRequestDto into a new ServiceItem entity.
     * - Used for create operations.
     */
    private ServiceItem mapToEntity(ServiceItemRequestDto request) {
        return ServiceItem.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .build();
    }

    /**
     * Updates an existing ServiceItem entity with fields from ServiceItemRequestDto.
     * - Used for update operations.
     */
    private void updateEntity(ServiceItem entity, ServiceItemRequestDto request) {
        entity.setName(request.getName());
        entity.setDescription(request.getDescription());
        entity.setPrice(request.getPrice());
    }

    /**
     * Maps ServiceItem entity into ServiceItemResponseDto.
     * - Used for returning data to the client.
     */
    private ServiceItemResponseDto mapToResponseDto(ServiceItem entity) {
        return ServiceItemResponseDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .build();
    }
}
