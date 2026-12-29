package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.response.AffordabilityResponse;
import com.shayan.smart_spend.api.response.BudgetAnalysisResponse;
import com.shayan.smart_spend.api.response.CategorySpendingResponse;
import com.shayan.smart_spend.api.response.FinancialComparisonResponse;
import com.shayan.smart_spend.api.response.FinancialSummaryResponse;
import com.shayan.smart_spend.api.response.MonthEndProjectionResponse;
import com.shayan.smart_spend.api.response.SafeToSpendResponse;
import com.shayan.smart_spend.api.response.SavingGoalAnalysisResponse;
import com.shayan.smart_spend.api.response.SpendingAlertResponse;
import com.shayan.smart_spend.api.response.SpendingTrendResponse;
import com.shayan.smart_spend.api.response.TopExpensesResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FinancialAnalysisService {

    FinancialSummaryResponse getFinancialSummary(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<CategorySpendingResponse> getCategorySpending(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    CategorySpendingResponse getCategorySpending(
            Long userId,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate
    );

    FinancialComparisonResponse compareExpenses(
            Long userId,
            LocalDate currentStartDate,
            LocalDate currentEndDate,
            LocalDate previousStartDate,
            LocalDate previousEndDate
    );

    FinancialComparisonResponse compareIncome(
            Long userId,
            LocalDate currentStartDate,
            LocalDate currentEndDate,
            LocalDate previousStartDate,
            LocalDate previousEndDate
    );

    BudgetAnalysisResponse analyzeBudget(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    );

    List<SavingGoalAnalysisResponse> analyzeSavingGoals(
            Long userId
    );

    AffordabilityResponse checkAffordability(
            Long userId,
            BigDecimal amount
    );

    /**
     * Projects month-end spending from the daily average so far and compares
     * the projection for budgeted categories against the month's total budget.
     *
     * @param userId unique identifier of the user
     * @param month month to project (1-12)
     * @param year year to project
     * @return projection; {@code hasData} is false for a future month
     */
    MonthEndProjectionResponse projectMonthEnd(
            Long userId,
            Integer month,
            Integer year
    );

    /**
     * Calculates how much the user can spend per day for the rest of the
     * current month while staying within their budgets.
     *
     * @param userId unique identifier of the user
     * @return safe-to-spend figures; {@code hasBudget} is false if no budgets are set
     */
    SafeToSpendResponse getSafeToSpend(
            Long userId
    );

    /**
     * Produces budget alerts for the current month, one per category at most,
     * most severe first.
     *
     * @param userId unique identifier of the user
     * @return alerts; empty if there are no budgets or nothing to report
     */
    List<SpendingAlertResponse> getSpendingAlerts(
            Long userId
    );

    /**
     * Retrieves the largest expenses within a date range.
     *
     * @param userId unique identifier of the user
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @param limit number of expenses to return; defaults to 5, capped at 20
     * @param categoryId optional category filter
     * @return top expenses, largest first
     */
    TopExpensesResponse getTopExpenses(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            Integer limit,
            Long categoryId
    );

    /**
     * Retrieves monthly spending totals for recent months, ending with the
     * current (partial) month, and the overall spending trend.
     *
     * @param userId unique identifier of the user
     * @param months number of months; defaults to 6, capped at 12
     * @param categoryId optional category filter
     * @return monthly totals, oldest first, with trend
     */
    SpendingTrendResponse getSpendingTrend(
            Long userId,
            Integer months,
            Long categoryId
    );
}