package com.shayan.smart_spend.security;

import com.shayan.smart_spend.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtEncoder jwtEncoder;

    /**
     * Generates a JWT containing the user's ID as the subject.
     *
     * @param user authenticated user
     * @return generated JWT
     */
    @Override
    public String generateToken(UserEntity user) {

        log.debug("Generating JWT for userId: {}", user.getId());

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(86400);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .issuedAt(now)
                .expiresAt(expiry)
                .build();

        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        log.debug("JWT generated for userId: {} | issuedAt: {} | expiresAt: {}", user.getId(), now, expiry);

        return token;
    }
}