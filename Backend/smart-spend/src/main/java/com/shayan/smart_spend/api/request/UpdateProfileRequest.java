package com.shayan.smart_spend.api.request;

import com.shayan.smart_spend.entity.enumarated.CurrencyCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Profile fields a user can change about themselves.
 */
public record UpdateProfileRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        CurrencyCode currency
) {
}
