package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Total spent on one day. Days without spending are left out.
 */
public record DailySpendingResponse(
        LocalDate date,
        BigDecimal amount
) {
}
