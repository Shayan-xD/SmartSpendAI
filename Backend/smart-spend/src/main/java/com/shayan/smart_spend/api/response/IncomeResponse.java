package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record IncomeResponse(
        Long id,
        String source,
        BigDecimal amount,
        LocalDate incomeDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
