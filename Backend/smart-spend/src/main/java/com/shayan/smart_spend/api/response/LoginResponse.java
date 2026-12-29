package com.shayan.smart_spend.api.response;

public record LoginResponse(
        String token,
        UserResponse user
) {
}