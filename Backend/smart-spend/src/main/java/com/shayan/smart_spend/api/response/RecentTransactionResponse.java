package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecentTransactionResponse(
        Long id,
        String title,
        BigDecimal amount,
        LocalDate transactionDate,
        String type,
        String categoryName
) {
}