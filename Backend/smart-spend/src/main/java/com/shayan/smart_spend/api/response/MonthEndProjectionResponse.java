package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

/**
 * Projected spending for a month.
 *
 * <p>{@code hasData} is false for a future month; day and spending fields are then null.
 * {@code monthComplete} is true for a past month; projections then equal actual totals.
 * Budget comparison fields are null when {@code hasBudget} is false.</p>
 */
public record MonthEndProjectionResponse(
        Integer month,
        Integer year,
        boolean hasData,
        boolean monthComplete,
        Integer daysInMonth,
        Integer daysElapsed,
        Integer daysLeft,
        BigDecimal totalSpentSoFar,
        BigDecimal averagePerDay,
        BigDecimal projectedMonthEndTotal,
        boolean hasBudget,
        BigDecimal totalBudget,
        BigDecimal budgetedSpentSoFar,
        BigDecimal projectedBudgetedTotal,
        BigDecimal projectedDifference,
        boolean projectedOverBudget,
        BigDecimal unbudgetedSpentSoFar
) {
}
