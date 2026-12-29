package com.shayan.smart_spend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Translates application exceptions into HTTP responses.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Returns 404 with a {@code message} field, which is where the mobile app
     * looks for the error text.
     *
     * @param exception exception describing the missing record
     * @return 404 response
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            ResourceNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }
}
