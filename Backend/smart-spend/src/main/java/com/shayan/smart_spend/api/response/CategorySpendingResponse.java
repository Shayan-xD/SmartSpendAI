package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

public record CategorySpendingResponse(
        String category,
        BigDecimal totalAmount,
        Long transactionCount
) {
}