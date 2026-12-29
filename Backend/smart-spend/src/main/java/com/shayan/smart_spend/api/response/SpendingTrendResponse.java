package com.shayan.smart_spend.api.response;

import com.shayan.smart_spend.entity.enumarated.SpendingTrend;

import java.math.BigDecimal;
import java.util.List;

/**
 * Monthly spending totals over recent months, oldest first, with an overall trend.
 *
 * <p>The trend compares the last completed month with the average of the
 * completed months before it. {@code averageMonthly} and {@code changePercentage}
 * are null when they cannot be calculated.</p>
 */
public record SpendingTrendResponse(
        Integer requestedMonths,
        Integer appliedMonths,
        boolean capped,
        String categoryName,
        List<MonthlySpendingResponse> points,
        BigDecimal averageMonthly,
        SpendingTrend trend,
        BigDecimal changePercentage
) {
}
