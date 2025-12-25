package com.service.servicehub.repository;

import com.service.servicehub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for User entity.
 * - Extends JpaRepository to get standard CRUD operations without manual implementation.
 * - Uses UUID as the primary key type.
 * - Adds custom query methods based on method naming conventions.
 */
public interface UserJpaRepository extends JpaRepository<User, UUID> {

    /**
     * Finds a user by email.
     * - Returns Optional to handle the case when the user is not found.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given email already exists.
     * - Used to enforce uniqueness at the application/service layer.
     */
    boolean existsByEmail(String email);
}
