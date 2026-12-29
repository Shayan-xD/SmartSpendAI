package com.shayan.smart_spend.api.response;

import com.shayan.smart_spend.entity.enumarated.CurrencyCode;

public record UserResponse(
        Long id,
        String name,
        String email,

        CurrencyCode currency
) {
}