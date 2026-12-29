package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingGoalAnalysisResponse(
        Long goalId,
        String title,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageCompleted,
        LocalDate deadline,
        boolean completed
) {
}