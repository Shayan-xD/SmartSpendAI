package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

/**
 * Daily safe-to-spend amount for the current month, based only on
 * spending in budgeted categories.
 *
 * <p>Amount fields are null when {@code hasBudget} is false.
 * {@code safeToSpendPerDay} is zero when {@code overBudget} is true.</p>
 */
public record SafeToSpendResponse(
        Integer month,
        Integer year,
        boolean hasBudget,
        BigDecimal totalBudget,
        BigDecimal budgetedSpent,
        BigDecimal remainingBudget,
        boolean overBudget,
        Integer daysLeftIncludingToday,
        boolean lastDayOfMonth,
        BigDecimal safeToSpendPerDay
) {
}
