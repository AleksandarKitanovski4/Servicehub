package com.service.servicehub.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom runtime exception representing a client-side error (HTTP 400).
 * - Use when the request is valid JSON and structurally correct, but business/domain rules are violated.
 * - Annotated with @ResponseStatus(BAD_REQUEST) so Spring returns HTTP 400 when this exception is thrown
 *   (unless a global exception handler overrides the response).
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    /**
     * Creates a BadRequestException with a message suitable for API responses.
     * - The message should clearly explain what rule was violated.
     */
    public BadRequestException(String message) {
        super(message);
    }
}
