package com.shayan.smart_spend.api.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BudgetUpdateRequest(

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal monthlyLimit,

        @NotNull
        @Min(1)
        @Max(12)
        Integer month,

        @NotNull
        @Min(2000)
        Integer year,

        @NotNull
        Long categoryId

) {
}
