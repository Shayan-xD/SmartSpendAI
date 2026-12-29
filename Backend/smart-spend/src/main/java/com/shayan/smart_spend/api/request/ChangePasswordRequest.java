package com.shayan.smart_spend.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Password change. The new password follows the same length rule as {@link RegisterRequest}.
 */
public record ChangePasswordRequest(

        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(min = 8, max = 100, message = "must be 8 to 100 characters")
        String newPassword
) {
}
