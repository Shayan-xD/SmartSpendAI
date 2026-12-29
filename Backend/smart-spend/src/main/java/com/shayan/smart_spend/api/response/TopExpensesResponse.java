package com.shayan.smart_spend.api.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Largest expenses within a date range, largest first.
 *
 * <p>{@code capped} is true when the requested limit exceeded the maximum
 * and {@code appliedLimit} was reduced. {@code totalInPeriod} covers every
 * matching expense in the range, not only the ones returned.</p>
 */
public record TopExpensesResponse(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate startDate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate endDate,
        String categoryName,
        Integer requestedLimit,
        Integer appliedLimit,
        boolean capped,
        List<ExpenseResponse> expenses,
        BigDecimal totalInPeriod
) {
}
