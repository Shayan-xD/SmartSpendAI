package com.shayan.smart_spend.security;

import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * Converts a validated JWT into an authenticated Spring Security token.
 *
 * <p>The JWT subject contains the database ID of the user. This converter
 * extracts that ID and verifies that the corresponding user still exists
 * in the database.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;

    /**
     * Converts a validated JWT into a Spring Security authentication token.
     *
     * <p>Spring Security has already validated the JWT signature and
     * expiration before this method is called.</p>
     *
     * @param jwt validated JWT
     * @return authentication token containing the authenticated user
     * @throws InvalidBearerTokenException if the JWT contains an invalid
     *                                     or non-existent user ID (answered with 401)
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        log.debug("Converting JWT to authentication token | subject: {}", jwt.getSubject());

        Long userId;

        try {
            userId = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException exception) {
            log.warn("JWT contains non-numeric subject: '{}'", jwt.getSubject());
            throw new InvalidBearerTokenException("Invalid user ID in JWT");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("JWT references non-existent userId: {}", userId);
                    return new InvalidBearerTokenException(
                            "User associated with JWT does not exist"
                    );
                });

        log.debug("JWT authenticated successfully | userId: {} | email: {}", user.getId(), user.getEmail());

        return new JwtAuthenticationToken(
                jwt,
                Collections.emptyList(),
                user.getEmail()
        );
    }
}