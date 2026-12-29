package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.response.BudgetOverviewResponse;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.api.response.CategorySpendingResponse;
import com.shayan.smart_spend.api.response.DashboardResponse;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.api.response.FinancialSummaryResponse;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.api.response.RecentTransactionResponse;
import com.shayan.smart_spend.api.response.SavingGoalAnalysisResponse;
import com.shayan.smart_spend.service.BudgetService;
import com.shayan.smart_spend.service.DashboardService;
import com.shayan.smart_spend.service.ExpenseService;
import com.shayan.smart_spend.service.FinancialAnalysisService;
import com.shayan.smart_spend.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    private final FinancialAnalysisService financialAnalysisService;
    private final BudgetService budgetService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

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

        YearMonth currentMonth = YearMonth.now();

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

        List<ExpenseResponse> expenses =
                expenseService.getAllExpenses(userId);

        transactions.addAll(
                expenses.stream()
                        .map(expense ->
                                new RecentTransactionResponse(
                                        expense.id(),
                                        expense.title(),
                                        expense.amount(),
                                        expense.expenseDate(),
                                        "EXPENSE",
                                        expense.categoryName()
                                )
                        )
                        .toList()
        );

        List<IncomeResponse> incomes =
                incomeService.getAllIncomes(userId);

        transactions.addAll(
                incomes.stream()
                        .map(income ->
                                new RecentTransactionResponse(
                                        income.id(),
                                        income.source(),
                                        income.amount(),
                                        income.incomeDate(),
                                        "INCOME",
                                        null
                                )
                        )
                        .toList()
        );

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
}