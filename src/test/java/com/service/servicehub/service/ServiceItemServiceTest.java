package com.service.servicehub.service;

import com.service.servicehub.dto.ServiceItemRequestDto;
import com.service.servicehub.dto.ServiceItemResponseDto;
import com.service.servicehub.model.ServiceItem;
import com.service.servicehub.repository.ServiceItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Unit tests for ServiceItemService using Mockito.
 * - Mocks ServiceItemRepository so no database is used.
 * - Verifies service behavior for findAll, findById, create, update, and delete.
 * - Uses AssertJ for assertions and BDDMockito for mocking style.
 */
@ExtendWith(MockitoExtension.class)
class ServiceItemServiceTest {

    @Mock
    private ServiceItemRepository serviceItemRepository;

    @InjectMocks
    private ServiceItemService serviceItemService;

    private UUID id;
    private ServiceItem entity;
    private ServiceItemRequestDto requestDto;

    /**
     * Prepares common test data before each test:
     * - Random UUID for the entity id
     * - ServiceItem entity used as repository return value
     * - Request DTO used as input for create/update methods
     */
    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        entity = ServiceItem.builder()
                .id(id)
                .name("Plumbing")
                .description("Fixing pipes")
                .price(new BigDecimal("100.00"))
                .build();

        requestDto = ServiceItemRequestDto.builder()
                .name("Plumbing")
                .description("Fixing pipes")
                .price(new BigDecimal("100.00"))
                .build();
    }

    /**
     * Verifies findAll(Pageable) returns a Page of response DTOs.
     * - Repository returns a Page<ServiceItem>.
     * - Service maps each entity to ServiceItemResponseDto.
     * - Asserts the mapped content and basic fields.
     */
    @Test
    void shouldReturnPagedServiceItems() {
        Page<ServiceItem> page = new PageImpl<>(
                List.of(entity),
                PageRequest.of(0, 10),
                1
        );

        given(serviceItemRepository.findAll(PageRequest.of(0, 10))).willReturn(page);

        Page<ServiceItemResponseDto> result = serviceItemService.findAll(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(id);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Plumbing");
    }

    /**
     * Verifies findById(UUID) returns a response DTO when entity exists.
     * - Repository returns Optional.of(entity).
     * - Service maps to response DTO and returns it.
     */
    @Test
    void shouldReturnServiceItemById() {
        given(serviceItemRepository.findById(id)).willReturn(Optional.of(entity));

        ServiceItemResponseDto result = serviceItemService.findById(id);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Plumbing");
    }

    /**
     * Verifies findById(UUID) throws when entity does not exist.
     * - Repository returns Optional.empty().
     * - Service throws ResponseStatusException (404 behavior).
     */
    @Test
    void shouldThrowNotFoundWhenServiceItemDoesNotExist() {
        given(serviceItemRepository.findById(id)).willReturn(Optional.empty());

        assertThatThrownBy(() -> serviceItemService.findById(id))
                .isInstanceOf(ResponseStatusException.class);
    }

    /**
     * Verifies create(requestDto) saves a new entity and returns response DTO.
     * - Repository save(...) returns an entity (with id).
     * - Service maps saved entity to response DTO and returns it.
     */
    @Test
    void shouldCreateServiceItem() {
        given(serviceItemRepository.save(org.mockito.ArgumentMatchers.any(ServiceItem.class)))
                .willReturn(entity);

        ServiceItemResponseDto result = serviceItemService.create(requestDto);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Plumbing");
    }

    /**
     * Verifies update(id, updateDto) updates an existing entity and returns updated response DTO.
     * - Repository returns existing entity for findById.
     * - Service updates fields on the existing entity, saves, and maps result to response DTO.
     * - Asserts updated fields in the returned DTO.
     */
    @Test
    void shouldUpdateServiceItem() {
        ServiceItemRequestDto updateDto = ServiceItemRequestDto.builder()
                .name("Updated")
                .description("Updated desc")
                .price(new BigDecimal("150.00"))
                .build();

        ServiceItem updatedEntity = ServiceItem.builder()
                .id(id)
                .name("Updated")
                .description("Updated desc")
                .price(new BigDecimal("150.00"))
                .build();

        given(serviceItemRepository.findById(id)).willReturn(Optional.of(entity));
        given(serviceItemRepository.save(entity)).willReturn(updatedEntity);

        ServiceItemResponseDto result = serviceItemService.update(id, updateDto);

        assertThat(result.getName()).isEqualTo("Updated");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("150.00"));
    }

    /**
     * Verifies delete(id) deletes by id when entity exists.
     * - Repository existsById(...) returns true.
     * - Service calls repository.deleteById(id).
     */
    @Test
    void shouldDeleteServiceItem() {
        given(serviceItemRepository.existsById(id)).willReturn(true);

        serviceItemService.delete(id);

        then(serviceItemRepository).should().deleteById(id);
    }
}
