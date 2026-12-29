package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.LoginRequest;
import com.shayan.smart_spend.api.request.RegisterRequest;
import com.shayan.smart_spend.api.response.LoginResponse;

public interface AuthService {
    /**
     * Registers a new user.
     *
     * @param request registration details
     * @return login response containing JWT and user details
     */
    LoginResponse register(RegisterRequest request);

    /**
     * Authenticates an existing user.
     *
     * @param request login credentials
     * @return login response containing JWT and user details
     */
    LoginResponse login(LoginRequest request);
}