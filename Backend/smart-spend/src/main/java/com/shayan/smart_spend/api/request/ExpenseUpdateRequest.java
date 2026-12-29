package com.shayan.smart_spend.api.request;

import com.shayan.smart_spend.entity.enumarated.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String title,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,

        @NotNull
        LocalDate expenseDate,

        @NotNull
        PaymentMethod paymentMethod,

        String notes,

        @NotNull
        Long categoryId

) {
}
