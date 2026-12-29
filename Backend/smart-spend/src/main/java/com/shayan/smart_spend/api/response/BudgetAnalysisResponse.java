package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

public record BudgetAnalysisResponse(
        String category,
        Integer month,
        Integer year,
        BigDecimal budgetLimit,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed,
        boolean exceeded
) {
}