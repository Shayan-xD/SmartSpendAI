package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

/**
 * Total spending for one month.
 *
 * <p>{@code partial} is true for the current month, which is not yet complete.</p>
 */
public record MonthlySpendingResponse(
        Integer month,
        Integer year,
        BigDecimal totalAmount,
        boolean partial
) {
}
