package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.response.AffordabilityResponse;
import com.shayan.smart_spend.api.response.BudgetAnalysisResponse;
import com.shayan.smart_spend.api.response.CategorySpendingResponse;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.api.response.FinancialComparisonResponse;
import com.shayan.smart_spend.api.response.FinancialSummaryResponse;
import com.shayan.smart_spend.api.response.MonthEndProjectionResponse;
import com.shayan.smart_spend.api.response.MonthlySpendingResponse;
import com.shayan.smart_spend.api.response.SafeToSpendResponse;
import com.shayan.smart_spend.api.response.SavingGoalAnalysisResponse;
import com.shayan.smart_spend.api.response.SpendingAlertResponse;
import com.shayan.smart_spend.api.response.SpendingTrendResponse;
import com.shayan.smart_spend.api.response.TopExpensesResponse;
import com.shayan.smart_spend.entity.BudgetEntity;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.entity.ExpenseEntity;
import com.shayan.smart_spend.entity.IncomeEntity;
import com.shayan.smart_spend.entity.SavingGoalEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.entity.enumarated.AlertSeverity;
import com.shayan.smart_spend.entity.enumarated.AlertType;
import com.shayan.smart_spend.entity.enumarated.SpendingTrend;
import com.shayan.smart_spend.mapper.ExpenseMapper;
import com.shayan.smart_spend.repository.BudgetRepository;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.repository.ExpenseRepository;
import com.shayan.smart_spend.repository.IncomeRepository;
import com.shayan.smart_spend.repository.SavingGoalRepository;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.FinancialAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Implementation of {@link FinancialAnalysisService}.
 *
 * <p>Handles financial calculations and combines data retrieved
 * from expenses, income, budgets, and saving goals.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinancialAnalysisServiceImpl
        implements FinancialAnalysisService {

    /**
     * Time zone used to determine "today" for month projections and safe-to-spend.
     */
    private static final ZoneId USER_ZONE = ZoneId.of("Asia/Karachi");

    /**
     * Percentage of a budget at which a near-limit alert is raised.
     */
    private static final BigDecimal NEAR_LIMIT_PERCENTAGE = BigDecimal.valueOf(75);

    /**
     * Minimum elapsed days in the month before projected-overspend alerts are raised.
     */
    private static final int MIN_DAYS_FOR_PROJECTION_ALERT = 7;

    private static final int DEFAULT_TOP_EXPENSES_LIMIT = 5;
    private static final int MAX_TOP_EXPENSES_LIMIT = 20;

    private static final int DEFAULT_TREND_MONTHS = 6;
    private static final int MAX_TREND_MONTHS = 12;

    /**
     * Percentage change (either direction) within which spending is considered stable.
     */
    private static final BigDecimal STABLE_TREND_BAND = BigDecimal.valueOf(10);

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final SavingGoalRepository savingGoalRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseMapper expenseMapper;

    /**
     * Returns a financial summary for a specified date range.
     *
     * <p>Net savings are calculated as:</p>
     *
     * <pre>
     * netSavings = totalIncome - totalExpenses
     * </pre>
     */
    @Override
    public FinancialSummaryResponse getFinancialSummary(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);
        getUser(userId);

        BigDecimal totalIncome =
                incomeRepository.sumIncome(
                        userId,
                        startDate,
                        endDate
                );

        BigDecimal totalExpenses =
                expenseRepository.sumExpenses(
                        userId,
                        startDate,
                        endDate
                );

        BigDecimal netSavings =
                totalIncome.subtract(totalExpenses);

        return new FinancialSummaryResponse(
                startDate,
                endDate,
                totalIncome,
                totalExpenses,
                netSavings
        );
    }

    /**
     * Returns spending grouped by category for a specified
     * date range.
     */
    @Override
    public List<CategorySpendingResponse> getCategorySpending(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);
        getUser(userId);

        return expenseRepository
                .getCategorySpending(
                        userId,
                        startDate,
                        endDate
                )
                .stream()
                .map(row -> new CategorySpendingResponse(
                        (String) row[1],
                        toBigDecimal(row[2]),
                        ((Number) row[3]).longValue()
                ))
                .toList();
    }

    /**
     * Returns spending for a specific category within
     * a specified date range.
     */
    @Override
    public CategorySpendingResponse getCategorySpending(
            Long userId,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);
        getUser(userId);

        BigDecimal totalAmount =
                expenseRepository.sumExpensesByCategory(
                        userId,
                        categoryId,
                        startDate,
                        endDate
                );

        long transactionCount =
                expenseRepository
                        .countByUserIdAndCategoryIdAndExpenseDateBetween(
                                userId,
                                categoryId,
                                startDate,
                                endDate
                        );

        String categoryName =
                expenseRepository
                        .findByUserIdAndCategoryId(
                                userId,
                                categoryId
                        )
                        .stream()
                        .findFirst()
                        .map(expense ->
                                expense.getCategory().getName()
                        )
                        .orElse("Unknown");

        return new CategorySpendingResponse(
                categoryName,
                totalAmount,
                transactionCount
        );
    }

    /**
     * Compares expense amounts between two periods.
     *
     * <p>The difference is calculated as:</p>
     *
     * <pre>
     * currentAmount - previousAmount
     * </pre>
     *
     * <p>The percentage change is calculated relative to
     * the previous period.</p>
     */
    @Override
    public FinancialComparisonResponse compareExpenses(
            Long userId,
            LocalDate currentStartDate,
            LocalDate currentEndDate,
            LocalDate previousStartDate,
            LocalDate previousEndDate
    ) {
        validateDateRange(currentStartDate, currentEndDate);
        validateDateRange(previousStartDate, previousEndDate);
        getUser(userId);

        BigDecimal currentAmount =
                expenseRepository.sumExpenses(
                        userId,
                        currentStartDate,
                        currentEndDate
                );

        BigDecimal previousAmount =
                expenseRepository.sumExpenses(
                        userId,
                        previousStartDate,
                        previousEndDate
                );

        return buildComparisonResponse(
                currentStartDate,
                currentEndDate,
                currentAmount,
                previousStartDate,
                previousEndDate,
                previousAmount
        );
    }

    /**
     * Compares income between two periods.
     */
    @Override
    public FinancialComparisonResponse compareIncome(
            Long userId,
            LocalDate currentStartDate,
            LocalDate currentEndDate,
            LocalDate previousStartDate,
            LocalDate previousEndDate
    ) {
        validateDateRange(currentStartDate, currentEndDate);
        validateDateRange(previousStartDate, previousEndDate);
        getUser(userId);

        BigDecimal currentAmount =
                incomeRepository.sumIncome(
                        userId,
                        currentStartDate,
                        currentEndDate
                );

        BigDecimal previousAmount =
                incomeRepository.sumIncome(
                        userId,
                        previousStartDate,
                        previousEndDate
                );

        return buildComparisonResponse(
                currentStartDate,
                currentEndDate,
                currentAmount,
                previousStartDate,
                previousEndDate,
                previousAmount
        );
    }

    /**
     * Analyzes a user's budget for a specific category and month.
     */
    @Override
    public BudgetAnalysisResponse analyzeBudget(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    ) {
        getUser(userId);

        BudgetEntity budget =
                budgetRepository
                        .findByUserIdAndCategoryIdAndMonthAndYear(
                                userId,
                                categoryId,
                                month,
                                year
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Budget not found for category: "
                                                + categoryId
                                                + ", month: "
                                                + month
                                                + ", year: "
                                                + year
                                )
                        );

        YearMonth yearMonth =
                YearMonth.of(year, month);

        LocalDate startDate =
                yearMonth.atDay(1);

        LocalDate endDate =
                yearMonth.atEndOfMonth();

        BigDecimal spentAmount =
                expenseRepository.sumExpensesByCategory(
                        userId,
                        categoryId,
                        startDate,
                        endDate
                );

        BigDecimal budgetLimit =
                budget.getMonthlyLimit();

        BigDecimal remainingAmount =
                budgetLimit.subtract(spentAmount);

        BigDecimal percentageUsed =
                calculatePercentage(
                        spentAmount,
                        budgetLimit
                );

        boolean exceeded =
                spentAmount.compareTo(budgetLimit) > 0;

        return new BudgetAnalysisResponse(
                budget.getCategory().getName(),
                month,
                year,
                budgetLimit,
                spentAmount,
                remainingAmount,
                percentageUsed,
                exceeded
        );
    }

    /**
     * Analyzes all saving goals belonging to a user.
     */
    @Override
    public List<SavingGoalAnalysisResponse> analyzeSavingGoals(
            Long userId
    ) {
        getUser(userId);

        return savingGoalRepository
                .findByUserId(userId)
                .stream()
                .map(this::toSavingGoalAnalysis)
                .toList();
    }

    /**
     * Determines whether the user can afford a purchase
     * based on their current financial balance.
     *
     * <p>Current balance is calculated as:</p>
     *
     * <pre>
     * totalIncome - totalExpenses
     * </pre>
     */
    @Override
    public AffordabilityResponse checkAffordability(
            Long userId,
            BigDecimal amount
    ) {
        getUser(userId);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than or equal to zero."
            );
        }

        BigDecimal totalIncome =
                incomeRepository
                        .findByUserId(userId)
                        .stream()
                        .map(IncomeEntity::getAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal totalExpenses =
                expenseRepository
                        .findByUserId(userId)
                        .stream()
                        .map(ExpenseEntity::getAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal availableAmount =
                totalIncome.subtract(totalExpenses);

        BigDecimal remainingAmount =
                availableAmount.subtract(amount);

        boolean affordable =
                remainingAmount.compareTo(BigDecimal.ZERO) >= 0;

        return new AffordabilityResponse(
                amount,
                availableAmount,
                remainingAmount,
                affordable
        );
    }

    /**
     * Projects month-end spending for a month.
     *
     * <p>Current month: spending from the 1st through today is averaged per
     * elapsed day (today included) and extended to the full month.
     * Past month: projections equal actual totals.
     * Future month: {@code hasData} is false and no amounts are projected.</p>
     *
     * <p>The budget comparison covers only categories that have a budget for
     * the month; spending in other categories is reported separately.</p>
     */
    @Override
    public MonthEndProjectionResponse projectMonthEnd(
            Long userId,
            Integer month,
            Integer year
    ) {
        getUser(userId);
        validateMonthAndYear(month, year);

        YearMonth targetMonth = YearMonth.of(year, month);
        LocalDate today = LocalDate.now(USER_ZONE);
        YearMonth currentMonth = YearMonth.from(today);
        int daysInMonth = targetMonth.lengthOfMonth();

        List<BudgetEntity> budgets =
                budgetRepository.findByUserIdAndMonthAndYear(
                        userId,
                        month,
                        year
                );

        boolean hasBudget = !budgets.isEmpty();
        BigDecimal totalBudget = hasBudget ? sumBudgetLimits(budgets) : null;

        if (targetMonth.isAfter(currentMonth)) {
            return new MonthEndProjectionResponse(
                    month,
                    year,
                    false,
                    false,
                    daysInMonth,
                    null,
                    null,
                    null,
                    null,
                    null,
                    hasBudget,
                    totalBudget,
                    null,
                    null,
                    null,
                    false,
                    null
            );
        }

        boolean monthComplete = targetMonth.isBefore(currentMonth);

        LocalDate startDate = targetMonth.atDay(1);
        LocalDate endDate = monthComplete
                ? targetMonth.atEndOfMonth()
                : today;

        int daysElapsed = monthComplete
                ? daysInMonth
                : today.getDayOfMonth();
        int daysLeft = daysInMonth - daysElapsed;

        BigDecimal totalSpentSoFar =
                expenseRepository.sumExpenses(
                        userId,
                        startDate,
                        endDate
                );

        BigDecimal budgetedSpentSoFar =
                sumBudgetedExpenses(
                        userId,
                        budgets,
                        startDate,
                        endDate
                );

        BigDecimal averagePerDay =
                totalSpentSoFar.divide(
                        BigDecimal.valueOf(daysElapsed),
                        2,
                        RoundingMode.HALF_UP
                );

        BigDecimal projectedMonthEndTotal = monthComplete
                ? totalSpentSoFar
                : projectToMonthEnd(totalSpentSoFar, daysElapsed, daysInMonth);

        BigDecimal projectedBudgetedTotal = null;
        BigDecimal projectedDifference = null;
        boolean projectedOverBudget = false;

        if (hasBudget) {
            projectedBudgetedTotal = monthComplete
                    ? budgetedSpentSoFar
                    : projectToMonthEnd(budgetedSpentSoFar, daysElapsed, daysInMonth);

            projectedDifference = totalBudget.subtract(projectedBudgetedTotal);
            projectedOverBudget = projectedDifference.compareTo(BigDecimal.ZERO) < 0;
        }

        return new MonthEndProjectionResponse(
                month,
                year,
                true,
                monthComplete,
                daysInMonth,
                daysElapsed,
                daysLeft,
                totalSpentSoFar,
                averagePerDay,
                projectedMonthEndTotal,
                hasBudget,
                totalBudget,
                hasBudget ? budgetedSpentSoFar : null,
                projectedBudgetedTotal,
                projectedDifference,
                projectedOverBudget,
                totalSpentSoFar.subtract(budgetedSpentSoFar)
        );
    }

    /**
     * Calculates the amount the user can spend per day for the rest of the
     * current month without exceeding their budgets.
     *
     * <p>Only spending in budgeted categories counts. Today is counted as a
     * spendable day, so on the last day of the month the daily amount equals
     * the remaining budget. When the budget is already exceeded, the daily
     * amount is zero.</p>
     */
    @Override
    public SafeToSpendResponse getSafeToSpend(
            Long userId
    ) {
        getUser(userId);

        LocalDate today = LocalDate.now(USER_ZONE);
        YearMonth currentMonth = YearMonth.from(today);
        int month = currentMonth.getMonthValue();
        int year = currentMonth.getYear();

        int daysLeftIncludingToday =
                currentMonth.lengthOfMonth() - today.getDayOfMonth() + 1;
        boolean lastDayOfMonth = daysLeftIncludingToday == 1;

        List<BudgetEntity> budgets =
                budgetRepository.findByUserIdAndMonthAndYear(
                        userId,
                        month,
                        year
                );

        if (budgets.isEmpty()) {
            return new SafeToSpendResponse(
                    month,
                    year,
                    false,
                    null,
                    null,
                    null,
                    false,
                    daysLeftIncludingToday,
                    lastDayOfMonth,
                    null
            );
        }

        BigDecimal totalBudget = sumBudgetLimits(budgets);

        BigDecimal budgetedSpent =
                sumBudgetedExpenses(
                        userId,
                        budgets,
                        currentMonth.atDay(1),
                        currentMonth.atEndOfMonth()
                );

        BigDecimal remainingBudget = totalBudget.subtract(budgetedSpent);
        boolean overBudget = remainingBudget.compareTo(BigDecimal.ZERO) < 0;

        BigDecimal safeToSpendPerDay = overBudget
                ? BigDecimal.ZERO
                : remainingBudget.divide(
                        BigDecimal.valueOf(daysLeftIncludingToday),
                        2,
                        RoundingMode.HALF_UP
                );

        return new SafeToSpendResponse(
                month,
                year,
                true,
                totalBudget,
                budgetedSpent,
                remainingBudget,
                overBudget,
                daysLeftIncludingToday,
                lastDayOfMonth,
                safeToSpendPerDay
        );
    }

    /**
     * Produces budget alerts for the current month.
     *
     * <p>Each budgeted category gets at most one alert, chosen in this order:</p>
     * <ol>
     *     <li>{@code BUDGET_EXCEEDED} (CRITICAL): spent more than the limit.</li>
     *     <li>{@code PROJECTED_OVERSPEND} (WARNING): within the limit now, but the
     *         month-end projection exceeds it. Only raised once at least
     *         {@value #MIN_DAYS_FOR_PROJECTION_ALERT} days of the month have elapsed.</li>
     *     <li>{@code BUDGET_NEAR_LIMIT} (WARNING): at least 75% of the limit used.</li>
     * </ol>
     *
     * <p>Alerts are sorted by severity, then by percentage used (highest first).</p>
     */
    @Override
    public List<SpendingAlertResponse> getSpendingAlerts(
            Long userId
    ) {
        getUser(userId);

        LocalDate today = LocalDate.now(USER_ZONE);
        YearMonth currentMonth = YearMonth.from(today);
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();
        int daysElapsed = today.getDayOfMonth();
        int daysInMonth = currentMonth.lengthOfMonth();

        List<BudgetEntity> budgets =
                budgetRepository.findByUserIdAndMonthAndYear(
                        userId,
                        currentMonth.getMonthValue(),
                        currentMonth.getYear()
                );

        List<SpendingAlertResponse> alerts = new ArrayList<>();

        for (BudgetEntity budget : budgets) {

            Long categoryId = budget.getCategory().getId();
            String categoryName = budget.getCategory().getName();
            BigDecimal budgetLimit = budget.getMonthlyLimit();

            BigDecimal spentAmount =
                    expenseRepository.sumExpensesByCategory(
                            userId,
                            categoryId,
                            startDate,
                            endDate
                    );

            BigDecimal percentageUsed =
                    calculatePercentage(
                            spentAmount,
                            budgetLimit
                    );

            if (spentAmount.compareTo(budgetLimit) > 0) {
                alerts.add(new SpendingAlertResponse(
                        AlertType.BUDGET_EXCEEDED,
                        AlertSeverity.CRITICAL,
                        categoryName,
                        budgetLimit,
                        spentAmount,
                        percentageUsed,
                        null
                ));
                continue;
            }

            if (daysElapsed >= MIN_DAYS_FOR_PROJECTION_ALERT) {

                BigDecimal spentToDate =
                        expenseRepository.sumExpensesByCategory(
                                userId,
                                categoryId,
                                startDate,
                                today
                        );

                BigDecimal projectedAmount =
                        projectToMonthEnd(spentToDate, daysElapsed, daysInMonth);

                if (projectedAmount.compareTo(budgetLimit) > 0) {
                    alerts.add(new SpendingAlertResponse(
                            AlertType.PROJECTED_OVERSPEND,
                            AlertSeverity.WARNING,
                            categoryName,
                            budgetLimit,
                            spentAmount,
                            percentageUsed,
                            projectedAmount
                    ));
                    continue;
                }
            }

            if (percentageUsed.compareTo(NEAR_LIMIT_PERCENTAGE) >= 0) {
                alerts.add(new SpendingAlertResponse(
                        AlertType.BUDGET_NEAR_LIMIT,
                        AlertSeverity.WARNING,
                        categoryName,
                        budgetLimit,
                        spentAmount,
                        percentageUsed,
                        null
                ));
            }
        }

        return alerts.stream()
                .sorted(
                        Comparator.comparing(SpendingAlertResponse::severity)
                                .thenComparing(
                                        SpendingAlertResponse::percentageUsed,
                                        Comparator.reverseOrder()
                                )
                )
                .toList();
    }

    /**
     * Retrieves the largest expenses within a date range, optionally
     * filtered by category.
     *
     * <p>The limit defaults to {@value #DEFAULT_TOP_EXPENSES_LIMIT} and is capped
     * at {@value #MAX_TOP_EXPENSES_LIMIT}.</p>
     */
    @Override
    public TopExpensesResponse getTopExpenses(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            Integer limit,
            Long categoryId
    ) {
        validateDateRange(startDate, endDate);
        getUser(userId);

        int requestedLimit = limit == null
                ? DEFAULT_TOP_EXPENSES_LIMIT
                : limit;

        if (requestedLimit < 1) {
            throw new IllegalArgumentException(
                    "Limit must be at least 1."
            );
        }

        boolean capped = requestedLimit > MAX_TOP_EXPENSES_LIMIT;
        int appliedLimit = Math.min(requestedLimit, MAX_TOP_EXPENSES_LIMIT);

        String categoryName = categoryId == null
                ? null
                : getCategory(categoryId).getName();

        PageRequest page = PageRequest.of(0, appliedLimit);

        List<ExpenseEntity> topExpenses = categoryId == null
                ? expenseRepository
                        .findByUserIdAndExpenseDateBetweenOrderByAmountDescExpenseDateDesc(
                                userId,
                                startDate,
                                endDate,
                                page
                        )
                : expenseRepository
                        .findByUserIdAndCategoryIdAndExpenseDateBetweenOrderByAmountDescExpenseDateDesc(
                                userId,
                                categoryId,
                                startDate,
                                endDate,
                                page
                        );

        List<ExpenseResponse> expenses = topExpenses.stream()
                .map(expenseMapper::toResponse)
                .toList();

        return new TopExpensesResponse(
                startDate,
                endDate,
                categoryName,
                requestedLimit,
                appliedLimit,
                capped,
                expenses,
                sumSpending(userId, categoryId, startDate, endDate)
        );
    }

    /**
     * Retrieves monthly spending totals for recent months, oldest first,
     * ending with the current month (marked partial, counted through today).
     *
     * <p>The number of months defaults to {@value #DEFAULT_TREND_MONTHS} and is
     * capped at {@value #MAX_TREND_MONTHS}.</p>
     *
     * <p>The trend compares the last completed month with the average of the
     * completed months before it. A change within ±10% is {@code STABLE}.
     * Fewer than two completed months gives {@code INSUFFICIENT_DATA}.
     * If the earlier average is zero, the trend is {@code STABLE} when the last
     * month is also zero, otherwise {@code INCREASING} with no percentage.</p>
     */
    @Override
    public SpendingTrendResponse getSpendingTrend(
            Long userId,
            Integer months,
            Long categoryId
    ) {
        getUser(userId);

        int requestedMonths = months == null
                ? DEFAULT_TREND_MONTHS
                : months;

        if (requestedMonths < 1) {
            throw new IllegalArgumentException(
                    "Months must be at least 1."
            );
        }

        boolean capped = requestedMonths > MAX_TREND_MONTHS;
        int appliedMonths = Math.min(requestedMonths, MAX_TREND_MONTHS);

        String categoryName = categoryId == null
                ? null
                : getCategory(categoryId).getName();

        LocalDate today = LocalDate.now(USER_ZONE);
        YearMonth currentMonth = YearMonth.from(today);

        List<MonthlySpendingResponse> points = new ArrayList<>();
        List<BigDecimal> completedTotals = new ArrayList<>();

        for (int offset = appliedMonths - 1; offset >= 0; offset--) {

            YearMonth yearMonth = currentMonth.minusMonths(offset);
            boolean partial = yearMonth.equals(currentMonth);

            BigDecimal totalAmount =
                    sumSpending(
                            userId,
                            categoryId,
                            yearMonth.atDay(1),
                            partial ? today : yearMonth.atEndOfMonth()
                    );

            points.add(new MonthlySpendingResponse(
                    yearMonth.getMonthValue(),
                    yearMonth.getYear(),
                    totalAmount,
                    partial
            ));

            if (!partial) {
                completedTotals.add(totalAmount);
            }
        }

        BigDecimal averageMonthly = completedTotals.isEmpty()
                ? null
                : average(completedTotals);

        SpendingTrend trend;
        BigDecimal changePercentage;

        if (completedTotals.size() < 2) {
            trend = SpendingTrend.INSUFFICIENT_DATA;
            changePercentage = null;
        } else {
            BigDecimal lastCompleted =
                    completedTotals.get(completedTotals.size() - 1);
            BigDecimal priorAverage =
                    average(completedTotals.subList(0, completedTotals.size() - 1));

            if (priorAverage.compareTo(BigDecimal.ZERO) == 0) {
                boolean noSpending = lastCompleted.compareTo(BigDecimal.ZERO) == 0;
                trend = noSpending ? SpendingTrend.STABLE : SpendingTrend.INCREASING;
                changePercentage = noSpending ? BigDecimal.ZERO : null;
            } else {
                changePercentage = calculatePercentageChange(lastCompleted, priorAverage);

                if (changePercentage.compareTo(STABLE_TREND_BAND) > 0) {
                    trend = SpendingTrend.INCREASING;
                } else if (changePercentage.compareTo(STABLE_TREND_BAND.negate()) < 0) {
                    trend = SpendingTrend.DECREASING;
                } else {
                    trend = SpendingTrend.STABLE;
                }
            }
        }

        return new SpendingTrendResponse(
                requestedMonths,
                appliedMonths,
                capped,
                categoryName,
                points,
                averageMonthly,
                trend,
                changePercentage
        );
    }

    /**
     * Sums a user's expenses within a date range, for one category or all.
     */
    private BigDecimal sumSpending(
            Long userId,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return categoryId == null
                ? expenseRepository.sumExpenses(userId, startDate, endDate)
                : expenseRepository.sumExpensesByCategory(userId, categoryId, startDate, endDate);
    }

    /**
     * Calculates the average of the given amounts, rounded to two decimals.
     */
    private BigDecimal average(
            List<BigDecimal> amounts
    ) {
        return amounts.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(
                        BigDecimal.valueOf(amounts.size()),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Retrieves a category by ID.
     *
     * @throws IllegalArgumentException if the category does not exist
     */
    private CategoryEntity getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Category not found with id: " + categoryId
                        )
                );
    }

    /**
     * Sums the monthly limits of the given budgets.
     */
    private BigDecimal sumBudgetLimits(
            List<BudgetEntity> budgets
    ) {
        return budgets.stream()
                .map(BudgetEntity::getMonthlyLimit)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * Sums the user's expenses in the budgeted categories within a date range.
     * Returns zero when there are no budgets.
     */
    private BigDecimal sumBudgetedExpenses(
            Long userId,
            List<BudgetEntity> budgets,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (budgets.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<Long> categoryIds = budgets.stream()
                .map(budget -> budget.getCategory().getId())
                .distinct()
                .toList();

        return expenseRepository.sumExpensesByCategories(
                userId,
                categoryIds,
                startDate,
                endDate
        );
    }

    /**
     * Extends spending so far to a full-month total at the same daily rate.
     */
    private BigDecimal projectToMonthEnd(
            BigDecimal spentSoFar,
            int daysElapsed,
            int daysInMonth
    ) {
        return spentSoFar
                .multiply(BigDecimal.valueOf(daysInMonth))
                .divide(
                        BigDecimal.valueOf(daysElapsed),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Validates that a month (1-12) and year are provided.
     */
    private void validateMonthAndYear(
            Integer month,
            Integer year
    ) {
        if (month == null || year == null) {
            throw new IllegalArgumentException(
                    "Month and year are required."
            );
        }

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12."
            );
        }
    }

    /**
     * Converts a saving goal entity into an analysis response.
     */
    private SavingGoalAnalysisResponse toSavingGoalAnalysis(
            SavingGoalEntity savingGoal
    ) {
        BigDecimal targetAmount =
                savingGoal.getTargetAmount();

        BigDecimal currentAmount =
                savingGoal.getCurrentAmount() == null
                        ? BigDecimal.ZERO
                        : savingGoal.getCurrentAmount();

        BigDecimal remainingAmount =
                targetAmount.subtract(currentAmount);

        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            remainingAmount = BigDecimal.ZERO;
        }

        BigDecimal percentageCompleted =
                calculatePercentage(
                        currentAmount,
                        targetAmount
                );

        boolean completed =
                currentAmount.compareTo(targetAmount) >= 0;

        return new SavingGoalAnalysisResponse(
                savingGoal.getId(),
                savingGoal.getTitle(),
                targetAmount,
                currentAmount,
                remainingAmount,
                percentageCompleted,
                savingGoal.getDeadline(),
                completed
        );
    }

    /**
     * Builds a comparison response from two financial periods.
     */
    private FinancialComparisonResponse buildComparisonResponse(
            LocalDate currentStartDate,
            LocalDate currentEndDate,
            BigDecimal currentAmount,
            LocalDate previousStartDate,
            LocalDate previousEndDate,
            BigDecimal previousAmount
    ) {
        BigDecimal difference =
                currentAmount.subtract(previousAmount);

        BigDecimal percentageChange =
                calculatePercentageChange(
                        currentAmount,
                        previousAmount
                );

        return new FinancialComparisonResponse(
                currentStartDate,
                currentEndDate,
                currentAmount,
                previousStartDate,
                previousEndDate,
                previousAmount,
                difference,
                percentageChange
        );
    }

    /**
     * Calculates a percentage.
     *
     * <p>Returns zero when the denominator is zero.</p>
     */
    private BigDecimal calculatePercentage(
            BigDecimal value,
            BigDecimal total
    ) {
        if (total == null
                || total.compareTo(BigDecimal.ZERO) == 0) {

            return BigDecimal.ZERO;
        }

        return value
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        total,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Calculates percentage change between two values.
     *
     * <p>Formula:</p>
     *
     * <pre>
     * ((current - previous) / previous) * 100
     * </pre>
     *
     * <p>When the previous value is zero, percentage change
     * cannot be meaningfully calculated, so zero is returned.</p>
     */
    private BigDecimal calculatePercentageChange(
            BigDecimal current,
            BigDecimal previous
    ) {
        if (previous == null
                || previous.compareTo(BigDecimal.ZERO) == 0) {

            return BigDecimal.ZERO;
        }

        return current
                .subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        previous,
                        2,
                        RoundingMode.HALF_UP
                );
    }

    /**
     * Converts an aggregate query result into BigDecimal.
     */
    private BigDecimal toBigDecimal(Object value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }

        if (value instanceof Number number) {
            return BigDecimal.valueOf(
                    number.doubleValue()
            );
        }

        return new BigDecimal(value.toString());
    }

    /**
     * Validates a date range.
     */
    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }

    /**
     * Retrieves a user by ID.
     */
    private UserEntity getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + userId
                        )
                );
    }
}