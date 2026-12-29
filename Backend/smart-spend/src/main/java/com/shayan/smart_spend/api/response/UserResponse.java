package com.shayan.smart_spend.api.response;

public record UserResponse(
        Long id,
        String name,
        String email
) {
}