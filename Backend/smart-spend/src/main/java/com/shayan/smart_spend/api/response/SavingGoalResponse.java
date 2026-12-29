package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SavingGoalResponse(
        Long id,
        String title,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal completionPercentage,
        LocalDate deadline,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}