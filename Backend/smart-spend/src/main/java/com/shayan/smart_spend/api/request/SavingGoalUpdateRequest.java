package com.shayan.smart_spend.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingGoalUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String title,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal targetAmount,

        @NotNull
        @DecimalMin(value = "0.00")
        BigDecimal currentAmount,

        LocalDate deadline

) {
}