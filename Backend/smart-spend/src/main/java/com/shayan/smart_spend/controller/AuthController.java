package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.LoginRequest;
import com.shayan.smart_spend.api.request.RegisterRequest;
import com.shayan.smart_spend.api.response.LoginResponse;
import com.shayan.smart_spend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller responsible for user authentication.
 *
 * <p>Provides endpoints for registering new users and
 * authenticating existing users.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a new user.
     *
     * @param request registration details
     * @return login response containing the JWT and user details
     */
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        log.info("Register request received for email: {}", request.email());

        LoginResponse response = authService.register(request);

        log.info("User registered successfully with email: {}", request.email());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Authenticates an existing user.
     *
     * @param request login credentials
     * @return login response containing the JWT and user details
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        log.info("Login request received for email: {}", request.email());

        LoginResponse response = authService.login(request);

        log.info("User authenticated successfully for email: {}", request.email());
        return ResponseEntity.ok(response);
    }
}