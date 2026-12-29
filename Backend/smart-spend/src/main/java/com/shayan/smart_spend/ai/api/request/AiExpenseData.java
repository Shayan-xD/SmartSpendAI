package com.shayan.smart_spend.ai.api.request;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents expense data extracted by the AI.
 *
 * @param amount expense amount
 * @param category expense category name
 * @param description expense description
 * @param date expense date
 * @param paymentMethod payment method used for the expense
 */
public record AiExpenseData(
        BigDecimal amount,
        String category,
        String description,
        LocalDate date,
        String paymentMethod
) {
}