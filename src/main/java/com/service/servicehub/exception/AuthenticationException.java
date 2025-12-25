package com.service.servicehub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom runtime exception used for authentication-related failures.
 * - Annotated with @ResponseStatus(UNAUTHORIZED) so Spring returns HTTP 401 when this exception is thrown
 *   (unless a global exception handler overrides the response).
 * - Message is passed to RuntimeException and can be used in error responses/logging.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class AuthenticationException extends RuntimeException {

    /**
     * Creates an AuthenticationException with a specific message.
     * - The message explains why authentication failed (example: invalid credentials).
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
