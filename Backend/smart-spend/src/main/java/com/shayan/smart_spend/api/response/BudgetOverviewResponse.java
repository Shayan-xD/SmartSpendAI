package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

public record BudgetOverviewResponse(
        BigDecimal totalBudget,
        BigDecimal totalSpent,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed,
        boolean exceeded
) {
}