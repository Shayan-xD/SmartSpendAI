package com.shayan.smart_spend.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Translates exceptions into HTTP responses.
 *
 * <p>Every body has a {@code message} field, which is where the mobile app looks
 * for the error text. 401 is used only for real authentication failures.</p>
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException exception) {
        return body(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Object> handleConflict(ConflictException exception) {
        return body(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * A database constraint caught a duplicate that slipped past the service checks.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException exception) {
        log.warn("Constraint violation: {}", exception.getMostSpecificCause().getMessage());
        return body(HttpStatus.CONFLICT, "This conflicts with an existing record.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgument(IllegalArgumentException exception) {
        return body(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * Failed login. The reply doesn't say whether the email or the password was wrong.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthentication(AuthenticationException exception) {
        return body(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception exception) {
        log.error("Unhandled exception", exception);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    /**
     * Lists every invalid field, e.g. "Password size must be between 8 and 100".
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(ApiExceptionHandler::describe)
                .distinct()
                .sorted()
                .collect(Collectors.joining(". "));

        return body(status, message.isEmpty() ? "The request is not valid." : message + ".");
    }

    /**
     * Malformed JSON, or a value of the wrong type such as an unknown currency.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        return body(status, "The request body is missing or has an invalid value.");
    }

    /**
     * All other Spring MVC errors (missing parameter, unknown path, wrong method...) keep their status.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            Object body,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        HttpStatus known = HttpStatus.resolve(status.value());
        String reason = known != null ? known.getReasonPhrase() : "Request failed";
        return ResponseEntity.status(status).headers(headers).body(Map.of("message", reason));
    }

    private static String describe(FieldError error) {
        String field = error.getField().replaceAll("([A-Z])", " $1").toLowerCase();
        return Character.toUpperCase(field.charAt(0)) + field.substring(1)
                + " " + error.getDefaultMessage();
    }

    private static ResponseEntity<Object> body(HttpStatusCode status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("message", message != null ? message : "The request is not valid."));
    }
}
