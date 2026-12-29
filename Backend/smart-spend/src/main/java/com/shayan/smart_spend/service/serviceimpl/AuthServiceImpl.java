package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.LoginRequest;
import com.shayan.smart_spend.api.request.RegisterRequest;
import com.shayan.smart_spend.api.response.LoginResponse;
import com.shayan.smart_spend.api.response.UserResponse;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ConflictException;
import com.shayan.smart_spend.mapper.UserMapper;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.security.JwtService;
import com.shayan.smart_spend.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Registers a new user and generates a JWT.
     *
     * @param request registration details
     * @return login response containing JWT and user details
     */
    @Override
    public LoginResponse register(RegisterRequest request) {
        log.debug("Attempting registration for email: {}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            log.warn("Registration failed — email already in use: {}", request.email());
            throw new ConflictException(
                    "An account with this email already exists."
            );
        }

        UserEntity user = new UserEntity();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        UserEntity savedUser = userRepository.save(user);
        log.debug("User persisted with id: {}", savedUser.getId());

        String token = jwtService.generateToken(savedUser);
        UserResponse userResponse = userMapper.toResponse(savedUser);

        log.info("User registered successfully | id: {} | email: {}", savedUser.getId(), savedUser.getEmail());
        return new LoginResponse(token, userResponse);
    }

    /**
     * Authenticates an existing user and generates a JWT.
     *
     * @param request login credentials
     * @return login response containing JWT and user details
     */
    @Override
    public LoginResponse login(LoginRequest request) {
        log.debug("Attempting authentication for email: {}", request.email());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        log.debug("Credentials verified for email: {}", request.email());

        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> {
                    log.warn("Authenticated user not found in database for email: {}", request.email());
                    return new IllegalArgumentException("User not found");
                });

        String token = jwtService.generateToken(user);
        UserResponse userResponse = userMapper.toResponse(user);

        log.info("User authenticated successfully | id: {} | email: {}", user.getId(), user.getEmail());
        return new LoginResponse(token, userResponse);
    }
}