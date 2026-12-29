package com.shayan.smart_spend.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Email(message = "must be a valid email address")
        String email,

        @NotBlank
        @Size(min = 8, max = 100, message = "must be 8 to 100 characters")
        String password

) {
}