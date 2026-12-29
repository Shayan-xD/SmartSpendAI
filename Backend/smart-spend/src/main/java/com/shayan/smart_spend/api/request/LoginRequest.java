package com.shayan.smart_spend.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank
        @Email(message = "must be a valid email address")
        String email,

        @NotBlank
        String password

) {
}
