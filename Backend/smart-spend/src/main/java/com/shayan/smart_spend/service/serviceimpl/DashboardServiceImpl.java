package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.response.BudgetOverviewResponse;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.api.response.CategorySpendingResponse;
import com.shayan.smart_spend.api.response.DailySpendingResponse;
import com.shayan.smart_spend.api.response.DashboardInsightsResponse;
import com.shayan.smart_spend.api.response.DashboardResponse;
import com.shayan.smart_spend.api.response.FinancialSummaryResponse;
import com.shayan.smart_spend.api.response.MonthTotalsResponse;
import com.shayan.smart_spend.api.response.RecentTransactionResponse;
import com.shayan.smart_spend.api.response.SavingGoalAnalysisResponse;
import com.shayan.smart_spend.repository.ExpenseRepository;
import com.shayan.smart_spend.repository.IncomeRepository;
import com.shayan.smart_spend.service.BudgetService;
import com.shayan.smart_spend.service.DashboardService;
import com.shayan.smart_spend.service.FinancialAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of {@link DashboardService}.
 *
 * <p>Aggregates financial information from multiple services
 * and prepares the data required by the application dashboard.</p>
 *
 * <p>The dashboard includes the user's current-month financial
 * summary, budget overview, category spending, saving goals,
 * and recent transactions.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    /**
     * Time zone used to decide which day and month it is, wherever the server runs.
     */
    private static final ZoneId USER_ZONE = ZoneId.of("Asia/Karachi");

    private static final int HISTORY_MONTHS = 6;

    private final FinancialAnalysisService financialAnalysisService;
    private final BudgetService budgetService;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;

    /**
     * {@inheritDoc}
     *
     * <p>The current calendar month is used to retrieve
     * month-specific financial information.</p>
     *
     * @param userId unique identifier of the user
     * @return aggregated dashboard information for the user
     */
    @Override
    public DashboardResponse getDashboard(Long userId) {

        YearMonth currentMonth = YearMonth.now(USER_ZONE);

        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        Integer month = currentMonth.getMonthValue();
        Integer year = currentMonth.getYear();

        FinancialSummaryResponse financialSummary =
                financialAnalysisService.getFinancialSummary(
                        userId,
                        startDate,
                        endDate
                );

        List<CategorySpendingResponse> categorySpending =
                financialAnalysisService.getCategorySpending(
                        userId,
                        startDate,
                        endDate
                );

        List<BudgetResponse> budgets =
                budgetService.getBudgetsByMonth(
                        userId,
                        month,
                        year
                );

        BudgetOverviewResponse budgetOverview =
                buildBudgetOverview(budgets);

        List<SavingGoalAnalysisResponse> savingGoals =
                financialAnalysisService.analyzeSavingGoals(userId);

        List<RecentTransactionResponse> recentTransactions =
                getRecentTransactions(userId);

        return new DashboardResponse(
                financialSummary,
                budgetOverview,
                categorySpending,
                savingGoals,
                recentTransactions
        );
    }

    /**
     * Builds an overall budget overview from the user's
     * budgets for the current month.
     *
     * <p>Total budget, total spent, remaining amount, and
     * percentage used are calculated across all categories.</p>
     *
     * @param budgets list of the user's budgets for the current month
     * @return aggregated budget overview
     */
    private BudgetOverviewResponse buildBudgetOverview(
            List<BudgetResponse> budgets
    ) {
        BigDecimal totalBudget = budgets.stream()
                .map(BudgetResponse::monthlyLimit)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        BigDecimal totalSpent = budgets.stream()
                .map(BudgetResponse::amountSpent)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        BigDecimal remainingAmount =
                totalBudget.subtract(totalSpent);

        BigDecimal percentageUsed =
                calculatePercentage(
                        totalSpent,
                        totalBudget
                );

        boolean exceeded =
                totalSpent.compareTo(totalBudget) > 0;

        return new BudgetOverviewResponse(
                totalBudget,
                totalSpent,
                remainingAmount,
                percentageUsed,
                exceeded
        );
    }

    /**
     * Retrieves and combines the user's recent income and
     * expense transactions.
     *
     * <p>Income and expense records are converted into a common
     * transaction format, sorted by transaction date in descending
     * order, and limited to the five most recent transactions.</p>
     *
     * @param userId unique identifier of the user
     * @return list containing the five most recent transactions
     */
    private List<RecentTransactionResponse> getRecentTransactions(
            Long userId
    ) {
        List<RecentTransactionResponse> transactions =
                new ArrayList<>();

        expenseRepository.findTop5ByUserIdOrderByExpenseDateDescIdDesc(userId)
                .forEach(expense -> transactions.add(
                        new RecentTransactionResponse(
                                expense.getId(),
                                expense.getTitle(),
                                expense.getAmount(),
                                expense.getExpenseDate(),
                                "EXPENSE",
                                expense.getCategory().getName()
                        )
                ));

        incomeRepository.findTop5ByUserIdOrderByIncomeDateDescIdDesc(userId)
                .forEach(income -> transactions.add(
                        new RecentTransactionResponse(
                                income.getId(),
                                income.getSource(),
                                income.getAmount(),
                                income.getIncomeDate(),
                                "INCOME",
                                null
                        )
                ));

        return transactions.stream()
                .sorted(
                        Comparator.comparing(
                                RecentTransactionResponse::transactionDate
                        ).reversed()
                )
                .limit(5)
                .toList();
    }

    /**
     * Calculates a percentage using the supplied value and total.
     *
     * <p>Returns zero when the total is null or zero to prevent
     * division-by-zero errors.</p>
     *
     * @param value value being converted to a percentage
     * @param total total value used as the denominator
     * @return calculated percentage rounded to two decimal places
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
     * {@inheritDoc}
     */
    @Override
    public DashboardInsightsResponse getInsights(Long userId) {

        LocalDate today = LocalDate.now(USER_ZONE);
        YearMonth currentMonth = YearMonth.from(today);
        YearMonth previousMonth = currentMonth.minusMonths(1);

        List<MonthTotalsResponse> history = getHistory(userId, currentMonth);
        MonthTotalsResponse current = history.getLast();
        MonthTotalsResponse previous = history.get(history.size() - 2);

        List<DailySpendingResponse> daily = expenseRepository
                .getDailyTotals(
                        userId,
                        previousMonth.atDay(1),
                        currentMonth.atEndOfMonth()
                )
                .stream()
                .map(row -> new DailySpendingResponse((LocalDate) row[0], (BigDecimal) row[1]))
                .toList();

        BigDecimal savingsRateChange =
                current.savingsRate() == null || previous.savingsRate() == null
                        ? null
                        : current.savingsRate().subtract(previous.savingsRate());

        return new DashboardInsightsResponse(
                today,
                incomeRepository.sumAllIncome(userId)
                        .subtract(expenseRepository.sumAllExpenses(userId)),
                current,
                previous,
                percentageChange(current.income(), previous.income()),
                percentageChange(current.expenses(), previous.expenses()),
                savingsRateChange,
                history,
                daily.stream()
                        .filter(day -> YearMonth.from(day.date()).equals(currentMonth))
                        .toList(),
                daily.stream()
                        .filter(day -> YearMonth.from(day.date()).equals(previousMonth))
                        .toList()
        );
    }

    /**
     * Totals the last six months, oldest first. Months without records are zero.
     */
    private List<MonthTotalsResponse> getHistory(Long userId, YearMonth currentMonth) {

        YearMonth firstMonth = currentMonth.minusMonths(HISTORY_MONTHS - 1L);
        LocalDate startDate = firstMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        Map<YearMonth, BigDecimal> income =
                byMonth(incomeRepository.getMonthlyTotals(userId, startDate, endDate));
        Map<YearMonth, BigDecimal> expenses =
                byMonth(expenseRepository.getMonthlyTotals(userId, startDate, endDate));

        List<MonthTotalsResponse> history = new ArrayList<>();
        for (YearMonth month = firstMonth; !month.isAfter(currentMonth); month = month.plusMonths(1)) {
            BigDecimal earned = income.getOrDefault(month, BigDecimal.ZERO);
            BigDecimal spent = expenses.getOrDefault(month, BigDecimal.ZERO);
            BigDecimal net = earned.subtract(spent);

            history.add(new MonthTotalsResponse(
                    month.getYear(),
                    month.getMonthValue(),
                    earned,
                    spent,
                    net,
                    earned.signum() > 0 ? calculatePercentage(net, earned) : null
            ));
        }
        return history;
    }

    private static Map<YearMonth, BigDecimal> byMonth(List<Object[]> rows) {
        Map<YearMonth, BigDecimal> totals = new HashMap<>();
        rows.forEach(row -> totals.put(
                YearMonth.of((Integer) row[0], (Integer) row[1]),
                (BigDecimal) row[2]
        ));
        return totals;
    }

    private BigDecimal percentageChange(BigDecimal current, BigDecimal previous) {
        return previous.signum() > 0
                ? calculatePercentage(current.subtract(previous), previous)
                : null;
    }
}
