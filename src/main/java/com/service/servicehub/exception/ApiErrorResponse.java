package com.service.servicehub.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Standard JSON error response used across the API.
 * - message: short summary of what went wrong
 * - errors: optional map with extra details (example: validation field -> message)
 * - @JsonInclude(NON_NULL) ensures "errors" is not included in JSON when it is null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

    private final String message;
    private final Map<String, String> errors;

    /**
     * Creates an error response with only a message.
     * - errors is set to null, so it will not appear in JSON output.
     */
    public ApiErrorResponse(String message) {
        this.message = message;
        this.errors = null;
    }

    /**
     * Creates an error response with a message and an errors map.
     * - Usually used for validation failures where multiple fields can fail.
     */
    public ApiErrorResponse(String message, Map<String, String> errors) {
        this.message = message;
        this.errors = errors;
    }

    /**
     * Returns the summary message for the error.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns optional detailed errors.
     * - Typically contains field validation errors (fieldName -> errorMessage).
     */
    public Map<String, String> getErrors() {
        return errors;
    }
}
