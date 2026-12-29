package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialComparisonResponse(
        LocalDate currentStartDate,
        LocalDate currentEndDate,
        BigDecimal currentAmount,

        LocalDate previousStartDate,
        LocalDate previousEndDate,
        BigDecimal previousAmount,

        BigDecimal difference,
        BigDecimal percentageChange
) {
}