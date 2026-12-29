package com.shayan.smart_spend.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;

@Configuration
public class AuditConfig {

    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            // Unauthenticated requests (e.g. register, login) produce no auditor.
            // createdBy/updatedBy are nullable so this is safe.
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || !(authentication instanceof JwtAuthenticationToken jwtAuth)) {
                return Optional.empty();
            }

            Jwt jwt = jwtAuth.getToken();

            try {
                return Optional.of(Long.parseLong(jwt.getSubject()));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        };
    }
}