package com.service.servicehub.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for ServiceItem.
 * Purpose:
 * - Keep API stable even if the entity changes.
 * - Return only the fields the client needs.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceItemResponseDto {
    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
}
