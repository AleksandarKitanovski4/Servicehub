package com.service.servicehub.repository;

import com.service.servicehub.model.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository for ServiceItem entity.
 * - Extends JpaRepository to get standard CRUD operations without manual implementation.
 * - Uses UUID as the primary key type for ServiceItem.
 * - Inherits methods like save, findById, findAll, deleteById, existsById, etc.
 */
public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {}
