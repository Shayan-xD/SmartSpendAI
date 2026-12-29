package com.shayan.smart_spend.security;

import com.shayan.smart_spend.entity.UserEntity;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    /**
     * Generates a JWT for the authenticated user.
     *
     * @param user authenticated user's security details
     * @return generated JWT
     */
    String generateToken(UserEntity user);
}