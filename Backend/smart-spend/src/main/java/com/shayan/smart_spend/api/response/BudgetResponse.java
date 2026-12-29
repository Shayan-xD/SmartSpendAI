package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BudgetResponse(
        Long id,
        BigDecimal monthlyLimit,
        Integer month,
        Integer year,
        Long categoryId,
        String categoryName,
        BigDecimal amountSpent,
        BigDecimal remainingAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
