package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

public record AffordabilityResponse(
        BigDecimal purchaseAmount,
        BigDecimal availableAmount,
        BigDecimal remainingAmount,
        boolean affordable
) {
}