package com.service.servicehub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom runtime exception representing a conflict with current server state (HTTP 409).
 * - Typical use: "already exists" scenarios or unique constraint violations.
 * - Annotated with @ResponseStatus(CONFLICT) so Spring returns HTTP 409 when this exception is thrown
 *   (unless a global exception handler overrides the response).
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictException extends RuntimeException {

    /**
     * Creates a ConflictException with a message suitable for API responses.
     * - The message should describe the conflict (example: "Email already exists").
     */
    public ConflictException(String message) {
        super(message);
    }
}
