package com.shayan.smart_spend.api.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Figures behind the dashboard's headline numbers and charts.
 *
 * @param today                 the server's current day, where the spending line ends
 * @param totalBalance          all recorded income minus all recorded expenses
 * @param currentMonth          totals of this month
 * @param previousMonth         totals of last month
 * @param incomeChange          percentage change against last month, or {@code null} if last month had none
 * @param expenseChange         percentage change against last month, or {@code null} if last month had none
 * @param savingsRateChange     change in percentage points, or {@code null} if either month has no income
 * @param history               the last six months, oldest first, including empty months
 * @param dailySpending         spending per day this month
 * @param previousDailySpending spending per day last month
 */
public record DashboardInsightsResponse(
        LocalDate today,
        BigDecimal totalBalance,
        MonthTotalsResponse currentMonth,
        MonthTotalsResponse previousMonth,
        BigDecimal incomeChange,
        BigDecimal expenseChange,
        BigDecimal savingsRateChange,
        List<MonthTotalsResponse> history,
        List<DailySpendingResponse> dailySpending,
        List<DailySpendingResponse> previousDailySpending
) {
}
