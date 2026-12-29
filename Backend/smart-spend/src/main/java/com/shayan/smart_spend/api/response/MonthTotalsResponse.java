package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;

/**
 * Income and spending of one calendar month.
 *
 * @param year        calendar year
 * @param month       month number, 1 to 12
 * @param income      total income
 * @param expenses    total expenses
 * @param net         income minus expenses
 * @param savingsRate net as a percentage of income, or {@code null} without income
 */
public record MonthTotalsResponse(
        int year,
        int month,
        BigDecimal income,
        BigDecimal expenses,
        BigDecimal net,
        BigDecimal savingsRate
) {
}
