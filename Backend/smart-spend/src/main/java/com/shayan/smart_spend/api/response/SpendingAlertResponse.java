package com.shayan.smart_spend.api.response;

import com.shayan.smart_spend.entity.enumarated.AlertSeverity;
import com.shayan.smart_spend.entity.enumarated.AlertType;

import java.math.BigDecimal;

/**
 * A budget alert for one category in the current month.
 *
 * <p>{@code projectedAmount} is only set for {@code PROJECTED_OVERSPEND}.</p>
 */
public record SpendingAlertResponse(
        AlertType type,
        AlertSeverity severity,
        String category,
        BigDecimal budgetLimit,
        BigDecimal spentAmount,
        BigDecimal percentageUsed,
        BigDecimal projectedAmount
) {
}
