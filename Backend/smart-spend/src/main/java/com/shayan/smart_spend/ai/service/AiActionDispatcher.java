package com.shayan.smart_spend.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shayan.smart_spend.ai.api.response.AiActionResponse;
import com.shayan.smart_spend.ai.api.response.AiActionResult;
import com.shayan.smart_spend.ai.entity.AiActionStatus;
import com.shayan.smart_spend.api.request.BudgetCreateRequest;
import com.shayan.smart_spend.api.request.BudgetUpdateRequest;
import com.shayan.smart_spend.api.request.ExpenseCreateRequest;
import com.shayan.smart_spend.api.request.ExpenseUpdateRequest;
import com.shayan.smart_spend.api.request.IncomeCreateRequest;
import com.shayan.smart_spend.api.request.IncomeUpdateRequest;
import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.api.response.CategoryResponse;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.api.response.SavingGoalResponse;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.entity.enumarated.PaymentMethod;
import com.shayan.smart_spend.mapper.CategoryMapper;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.service.BudgetService;
import com.shayan.smart_spend.service.CategoryService;
import com.shayan.smart_spend.service.ExpenseService;
import com.shayan.smart_spend.service.FinancialAnalysisService;
import com.shayan.smart_spend.service.IncomeService;
import com.shayan.smart_spend.service.SavingGoalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Dispatches structured AI actions to the appropriate application business service.
 *
 * <p>The AI is responsible for understanding the user's natural-language request
 * and returning an {@link AiActionResponse}. This class is responsible for validating
 * the extracted data, converting it into application request DTOs, and invoking
 * the appropriate business service.</p>
 *
 * <p>Supported action domains:</p>
 * <ul>
 *   <li>Expenses — CRUD and date/category-based queries</li>
 *   <li>Income — CRUD and date-based queries</li>
 *   <li>Budgets — CRUD and month/category-based queries</li>
 *   <li>Saving Goals — CRUD</li>
 *   <li>Categories — read-only</li>
 *   <li>Financial Analysis — summaries, comparisons, and affordability checks</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiActionDispatcher {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final BudgetService budgetService;
    private final SavingGoalService savingGoalService;
    private final FinancialAnalysisService financialAnalysisService;
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper;

    // =========================================================
    // DISPATCH
    // =========================================================

    /**
     * Dispatches an AI-generated action to the appropriate business service.
     *
     * <p>The action string from {@link AiActionResponse} is normalized to uppercase
     * before matching. If the action is unrecognized or data is missing, an appropriate
     * {@link AiActionStatus} is returned without throwing.</p>
     *
     * @param userId    the authenticated user's ID
     * @param aiResponse the structured response returned by the AI
     * @return the result of the executed action
     */
    public AiActionResult dispatch(Long userId, AiActionResponse aiResponse) {

        if (aiResponse == null || aiResponse.action() == null) {
            return needsInput("I couldn't determine what action you want me to perform.");
        }

        String action = aiResponse.action().trim().toUpperCase();
        Map<String, Object> data = aiResponse.data() == null ? Map.of() : aiResponse.data();

        try {
            return switch (action) {

                // ---------------------------------------------------------
                // EXPENSE ACTIONS
                // ---------------------------------------------------------

                case "CREATE_EXPENSE"               -> createExpense(userId, data);
                case "GET_EXPENSE"                  -> getExpense(userId, data);
                case "GET_EXPENSES"                 -> getExpenses(userId, data);
                case "SEARCH_EXPENSES"              -> searchExpenses(userId, data);
                case "GET_EXPENSES_BY_CATEGORY"     -> getExpensesByCategory(userId, data);
                case "GET_EXPENSES_BY_DATE_RANGE"   -> getExpensesByDateRange(userId, data);
                case "UPDATE_EXPENSE"               -> updateExpense(userId, data);
                case "DELETE_EXPENSE"               -> deleteExpense(userId, data);

                // ---------------------------------------------------------
                // INCOME ACTIONS
                // ---------------------------------------------------------

                case "CREATE_INCOME"                -> createIncome(userId, data);
                case "GET_INCOME"                   -> getIncome(userId, data);
                case "GET_INCOMES"                  -> getIncomes(userId, data);
                case "SEARCH_INCOMES"               -> searchIncomes(userId, data);
                case "GET_INCOMES_BY_DATE_RANGE"    -> getIncomesByDateRange(userId, data);
                case "UPDATE_INCOME"                -> updateIncome(userId, data);
                case "DELETE_INCOME"                -> deleteIncome(userId, data);

                // ---------------------------------------------------------
                // BUDGET ACTIONS
                // ---------------------------------------------------------

                case "CREATE_BUDGET"                        -> createBudget(userId, data);
                case "GET_BUDGET"                           -> getBudget(userId, data);
                case "GET_BUDGETS"                          -> getBudgets(userId, data);
                case "GET_BUDGETS_BY_MONTH"                 -> getBudgetsByMonth(userId, data);
                case "GET_BUDGET_BY_CATEGORY_AND_MONTH"     -> getBudgetByCategoryAndMonth(userId, data);
                case "UPDATE_BUDGET"                        -> updateBudget(userId, data);
                case "DELETE_BUDGET"                        -> deleteBudget(userId, data);

                // ---------------------------------------------------------
                // SAVING GOAL ACTIONS
                // ---------------------------------------------------------

                case "CREATE_SAVING_GOAL"   -> createSavingGoal(userId, data);
                case "GET_SAVING_GOAL"      -> getSavingGoal(userId, data);
                case "GET_SAVING_GOALS"     -> getSavingGoals(userId);
                case "UPDATE_SAVING_GOAL"   -> updateSavingGoal(userId, data);
                case "DELETE_SAVING_GOAL"   -> deleteSavingGoal(userId, data);

                // ---------------------------------------------------------
                // CATEGORY ACTIONS  (read-only)
                // ---------------------------------------------------------

                case "GET_CATEGORIES"   -> getCategories();
                case "GET_CATEGORY"     -> getCategory(data);

                // ---------------------------------------------------------
                // FINANCIAL ANALYSIS
                // ---------------------------------------------------------

                case "GET_FINANCIAL_SUMMARY"            -> getFinancialSummary(userId, data);
                case "GET_CATEGORY_SPENDING"            -> getCategorySpending(userId, data);
                case "GET_CATEGORY_SPENDING_BY_CATEGORY"-> getCategorySpendingByCategory(userId, data);
                case "COMPARE_EXPENSES"                 -> compareExpenses(userId, data);
                case "COMPARE_INCOME"                   -> compareIncome(userId, data);
                case "ANALYZE_BUDGET"                   -> analyzeBudget(userId, data);
                case "ANALYZE_SAVING_GOALS"             -> analyzeSavingGoals(userId);
                case "CHECK_AFFORDABILITY"              -> checkAffordability(userId, data);
                case "PROJECT_MONTH_END"                -> projectMonthEnd(userId, data);
                case "GET_SAFE_TO_SPEND"                -> getSafeToSpend(userId);
                case "GET_SPENDING_ALERTS"              -> getSpendingAlerts(userId);
                case "GET_TOP_EXPENSES"                 -> getTopExpenses(userId, data);
                case "GET_SPENDING_TREND"               -> getSpendingTrend(userId, data);

                default -> new AiActionResult(
                        AiActionStatus.ERROR,
                        "I don't know how to handle that request yet.",
                        null
                );
            };

        } catch (IllegalArgumentException e) {
            return new AiActionResult(AiActionStatus.NEEDS_INPUT, e.getMessage(), null);

        } catch (RuntimeException e) {
            log.error("AI action {} failed for user ID {}: {}", action, userId, e.toString());
            return new AiActionResult(
                    AiActionStatus.ERROR,
                    "I couldn't complete that operation right now.",
                    null
            );
        }
    }


    // =========================================================
    // EXPENSE
    // =========================================================

    /**
     * Creates a new expense record for the given user.
     *
     * <p>Requires: {@code amount}, {@code date}, {@code paymentMethod}, {@code category}.
     * Optional: {@code title}, {@code notes}. If {@code title} is absent, the category
     * name is used as a fallback.</p>
     */
    private AiActionResult createExpense(Long userId, Map<String, Object> data) {

        BigDecimal amount         = getRequiredBigDecimal(data, "amount");
        LocalDate date            = getRequiredDate(data, "date");
        String paymentMethodValue = getRequiredString(data, "paymentMethod");
        String categoryName       = getRequiredString(data, "category");
        String title              = getOptionalString(data, "title");
        String notes              = getOptionalString(data, "notes");

        CategoryEntity category   = findCategory(categoryName);
        PaymentMethod paymentMethod = parsePaymentMethod(paymentMethodValue);

        ExpenseCreateRequest request = new ExpenseCreateRequest(
                title != null ? title : categoryName,
                amount,
                date,
                paymentMethod,
                notes,
                category.getId()
        );

        ExpenseResponse expense = expenseService.createExpense(userId, request);
        return success("Expense created successfully.", expense);
    }

    /**
     * Retrieves a single expense by its ID.
     *
     * <p>Requires: {@code expenseId}.</p>
     */
    private AiActionResult getExpense(Long userId, Map<String, Object> data) {

        Long expenseId       = getRequiredLong(data, "expenseId");
        ExpenseResponse expense = expenseService.getExpenseById(userId, expenseId);
        return success("Expense retrieved successfully.", expense);
    }

    /**
     * Retrieves all expense records for the given user.
     */
    private AiActionResult getExpenses(Long userId, Map<String, Object> data) {

        List<ExpenseResponse> expenses = expenseService.getAllExpenses(userId);
        return success("Expenses retrieved successfully.", expenses);
    }

    /**
     * Searches expenses by title for the given user.
     *
     * <p>Requires: {@code title}.</p>
     */
    private AiActionResult searchExpenses(Long userId, Map<String, Object> data) {

        String title              = getRequiredString(data, "title");
        List<ExpenseResponse> expenses = expenseService.searchExpenses(userId, title);
        return success("Matching expenses retrieved successfully.", expenses);
    }

    /**
     * Retrieves all expenses belonging to a specific category.
     *
     * <p>Requires: {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult getExpensesByCategory(Long userId, Map<String, Object> data) {

        Long categoryId            = resolveCategoryId(data);
        List<ExpenseResponse> expenses = expenseService.getExpensesByCategory(userId, categoryId);
        return success("Category expenses retrieved successfully.", expenses);
    }

    /**
     * Retrieves expenses within a given date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate} (inclusive, {@code yyyy-MM-dd}).</p>
     */
    private AiActionResult getExpensesByDateRange(Long userId, Map<String, Object> data) {

        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        List<ExpenseResponse> expenses = expenseService.getExpensesByDateRange(userId, startDate, endDate);
        return success("Expenses retrieved successfully.", expenses);
    }

    /**
     * Updates an existing expense record (partial update).
     *
     * <p>Requires: {@code expenseId}.
     * Optional: {@code amount}, {@code date}, {@code paymentMethod}, {@code category},
     * {@code title}, {@code notes}. Any field left null keeps the expense's current
     * value, loaded through the user-scoped service lookup.</p>
     */
    private AiActionResult updateExpense(Long userId, Map<String, Object> data) {

        Long expenseId           = getRequiredLong(data, "expenseId");
        ExpenseResponse existing = expenseService.getExpenseById(userId, expenseId);

        BigDecimal amount         = getOptionalBigDecimal(data, "amount");
        LocalDate date            = getOptionalDate(data, "date");
        String paymentMethodValue = getOptionalString(data, "paymentMethod");
        String categoryName       = getOptionalString(data, "category");
        String title              = getOptionalString(data, "title");
        String notes              = getOptionalString(data, "notes");

        ExpenseUpdateRequest request = new ExpenseUpdateRequest(
                title != null ? title : existing.title(),
                amount != null ? amount : existing.amount(),
                date != null ? date : existing.expenseDate(),
                paymentMethodValue != null ? parsePaymentMethod(paymentMethodValue) : existing.paymentMethod(),
                notes != null ? notes : existing.notes(),
                categoryName != null ? findCategory(categoryName).getId() : existing.categoryId()
        );

        ExpenseResponse expense = expenseService.updateExpense(userId, expenseId, request);
        return success("Expense updated successfully.", expense);
    }

    /**
     * Deletes an expense record by its ID.
     *
     * <p>Requires: {@code expenseId}.</p>
     */
    private AiActionResult deleteExpense(Long userId, Map<String, Object> data) {

        Long expenseId = getRequiredLong(data, "expenseId");
        expenseService.deleteExpense(userId, expenseId);
        return success("Expense deleted successfully.", null);
    }


    // =========================================================
    // INCOME
    // =========================================================

    /**
     * Creates a new income record for the given user.
     *
     * <p>Requires: {@code source}, {@code amount}, {@code date}.</p>
     */
    private AiActionResult createIncome(Long userId, Map<String, Object> data) {

        String source     = getRequiredString(data, "source");
        BigDecimal amount = getRequiredBigDecimal(data, "amount");
        LocalDate date    = getRequiredDate(data, "date");

        IncomeCreateRequest request = new IncomeCreateRequest(source, amount, date);
        IncomeResponse income = incomeService.createIncome(userId, request);
        return success("Income created successfully.", income);
    }

    /**
     * Retrieves a single income record by its ID.
     *
     * <p>Requires: {@code incomeId}.</p>
     */
    private AiActionResult getIncome(Long userId, Map<String, Object> data) {

        Long incomeId      = getRequiredLong(data, "incomeId");
        IncomeResponse income = incomeService.getIncomeById(userId, incomeId);
        return success("Income retrieved successfully.", income);
    }

    /**
     * Retrieves all income records for the given user.
     */
    private AiActionResult getIncomes(Long userId, Map<String, Object> data) {

        List<IncomeResponse> incomes = incomeService.getAllIncomes(userId);
        return success("Income records retrieved successfully.", incomes);
    }

    /**
     * Searches income records by source for the given user.
     *
     * <p>Requires: {@code source}.</p>
     */
    private AiActionResult searchIncomes(Long userId, Map<String, Object> data) {

        String source              = getRequiredString(data, "source");
        List<IncomeResponse> incomes = incomeService.searchIncomes(userId, source);
        return success("Matching income records retrieved successfully.", incomes);
    }

    /**
     * Retrieves income records within a given date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate} (inclusive, {@code yyyy-MM-dd}).</p>
     */
    private AiActionResult getIncomesByDateRange(Long userId, Map<String, Object> data) {

        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        List<IncomeResponse> incomes = incomeService.getIncomesByDateRange(userId, startDate, endDate);
        return success("Income records retrieved successfully.", incomes);
    }

    /**
     * Updates an existing income record (partial update).
     *
     * <p>Requires: {@code incomeId}.
     * Optional: {@code source}, {@code amount}, {@code date}. Any field left null keeps
     * the income's current value, loaded through the user-scoped service lookup.</p>
     */
    private AiActionResult updateIncome(Long userId, Map<String, Object> data) {

        Long incomeId           = getRequiredLong(data, "incomeId");
        IncomeResponse existing = incomeService.getIncomeById(userId, incomeId);

        String source     = getOptionalString(data, "source");
        BigDecimal amount = getOptionalBigDecimal(data, "amount");
        LocalDate date    = getOptionalDate(data, "date");

        IncomeUpdateRequest request = new IncomeUpdateRequest(
                source != null ? source : existing.source(),
                amount != null ? amount : existing.amount(),
                date != null ? date : existing.incomeDate()
        );
        IncomeResponse income = incomeService.updateIncome(userId, incomeId, request);
        return success("Income updated successfully.", income);
    }

    /**
     * Deletes an income record by its ID.
     *
     * <p>Requires: {@code incomeId}.</p>
     */
    private AiActionResult deleteIncome(Long userId, Map<String, Object> data) {

        Long incomeId = getRequiredLong(data, "incomeId");
        incomeService.deleteIncome(userId, incomeId);
        return success("Income deleted successfully.", null);
    }


    // =========================================================
    // BUDGET
    // =========================================================

    /**
     * Creates a new budget entry for the given user.
     *
     * <p>Requires: {@code monthlyLimit}, {@code month}, {@code year},
     * and either {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult createBudget(Long userId, Map<String, Object> data) {

        BigDecimal monthlyLimit = getRequiredBigDecimal(data, "monthlyLimit");
        Integer month           = getRequiredInteger(data, "month");
        Integer year            = getRequiredInteger(data, "year");
        Long categoryId         = resolveCategoryId(data);

        BudgetCreateRequest request = new BudgetCreateRequest(monthlyLimit, month, year, categoryId);
        BudgetResponse budget = budgetService.createBudget(userId, request);
        return success("Budget created successfully.", budget);
    }

    /**
     * Retrieves a single budget entry by its ID.
     *
     * <p>Requires: {@code budgetId}.</p>
     */
    private AiActionResult getBudget(Long userId, Map<String, Object> data) {

        Long budgetId      = getRequiredLong(data, "budgetId");
        BudgetResponse budget = budgetService.getBudgetById(userId, budgetId);
        return success("Budget retrieved successfully.", budget);
    }

    /**
     * Retrieves all budget entries for the given user.
     */
    private AiActionResult getBudgets(Long userId, Map<String, Object> data) {

        List<BudgetResponse> budgets = budgetService.getAllBudgets(userId);
        return success("Budgets retrieved successfully.", budgets);
    }

    /**
     * Retrieves all budgets for a specific month and year.
     *
     * <p>Requires: {@code month}, {@code year}.</p>
     */
    private AiActionResult getBudgetsByMonth(Long userId, Map<String, Object> data) {

        Integer month = getRequiredInteger(data, "month");
        Integer year  = getRequiredInteger(data, "year");

        List<BudgetResponse> budgets = budgetService.getBudgetsByMonth(userId, month, year);
        return success("Budgets retrieved successfully.", budgets);
    }

    /**
     * Retrieves the budget for a specific category and month.
     *
     * <p>Requires: {@code month}, {@code year}, and either
     * {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult getBudgetByCategoryAndMonth(Long userId, Map<String, Object> data) {

        Long categoryId = resolveCategoryId(data);
        Integer month   = getRequiredInteger(data, "month");
        Integer year    = getRequiredInteger(data, "year");

        BudgetResponse budget = budgetService.getBudgetByCategoryAndMonth(userId, categoryId, month, year);
        return success("Budget retrieved successfully.", budget);
    }

    /**
     * Updates an existing budget entry (partial update).
     *
     * <p>Requires: {@code budgetId}.
     * Optional: {@code monthlyLimit}, {@code month}, {@code year}, and either
     * {@code categoryId} or {@code category} (name). Any field left null keeps the
     * budget's current value, loaded through the user-scoped service lookup.</p>
     */
    private AiActionResult updateBudget(Long userId, Map<String, Object> data) {

        Long budgetId           = getRequiredLong(data, "budgetId");
        BudgetResponse existing = budgetService.getBudgetById(userId, budgetId);

        BigDecimal monthlyLimit = getOptionalBigDecimal(data, "monthlyLimit");
        Integer month           = getOptionalInteger(data, "month");
        Integer year            = getOptionalInteger(data, "year");
        boolean categoryGiven   = data.get("categoryId") != null
                || getOptionalString(data, "category") != null;

        BudgetUpdateRequest request = new BudgetUpdateRequest(
                monthlyLimit != null ? monthlyLimit : existing.monthlyLimit(),
                month != null ? month : existing.month(),
                year != null ? year : existing.year(),
                categoryGiven ? resolveCategoryId(data) : existing.categoryId()
        );
        BudgetResponse budget = budgetService.updateBudget(userId, budgetId, request);
        return success("Budget updated successfully.", budget);
    }

    /**
     * Deletes a budget entry by its ID.
     *
     * <p>Requires: {@code budgetId}.</p>
     */
    private AiActionResult deleteBudget(Long userId, Map<String, Object> data) {

        Long budgetId = getRequiredLong(data, "budgetId");
        budgetService.deleteBudget(userId, budgetId);
        return success("Budget deleted successfully.", null);
    }


    // =========================================================
    // SAVING GOALS
    // =========================================================

    /**
     * Creates a new saving goal for the given user.
     *
     * <p>Requires: {@code title}, {@code targetAmount}.
     * Optional: {@code currentAmount}, {@code deadline}.</p>
     */
    private AiActionResult createSavingGoal(Long userId, Map<String, Object> data) {

        String title               = getRequiredString(data, "title");
        BigDecimal targetAmount    = getRequiredBigDecimal(data, "targetAmount");
        BigDecimal currentAmount   = getOptionalBigDecimal(data, "currentAmount");
        LocalDate deadline         = getOptionalDate(data, "deadline");

        SavingGoalCreateRequest request = new SavingGoalCreateRequest(
                title, targetAmount, currentAmount, deadline
        );

        SavingGoalResponse savingGoal = savingGoalService.createSavingGoal(userId, request);
        return success("Saving goal created successfully.", savingGoal);
    }

    /**
     * Retrieves a single saving goal by its ID.
     *
     * <p>Requires: {@code savingGoalId}.</p>
     */
    private AiActionResult getSavingGoal(Long userId, Map<String, Object> data) {

        Long savingGoalId          = getRequiredLong(data, "savingGoalId");
        SavingGoalResponse savingGoal = savingGoalService.getSavingGoalById(userId, savingGoalId);
        return success("Saving goal retrieved successfully.", savingGoal);
    }

    /**
     * Retrieves all saving goals for the given user.
     */
    private AiActionResult getSavingGoals(Long userId) {

        List<SavingGoalResponse> savingGoals = savingGoalService.getAllSavingGoals(userId);
        return success("Saving goals retrieved successfully.", savingGoals);
    }

    /**
     * Updates an existing saving goal (partial update).
     *
     * <p>Requires: {@code savingGoalId}.
     * Optional: {@code title}, {@code targetAmount}, {@code currentAmount},
     * {@code deadline}. Any field left null keeps the goal's current value, loaded
     * through the user-scoped service lookup.</p>
     */
    private AiActionResult updateSavingGoal(Long userId, Map<String, Object> data) {

        Long savingGoalId           = getRequiredLong(data, "savingGoalId");
        SavingGoalResponse existing = savingGoalService.getSavingGoalById(userId, savingGoalId);

        String title             = getOptionalString(data, "title");
        BigDecimal targetAmount  = getOptionalBigDecimal(data, "targetAmount");
        BigDecimal currentAmount = getOptionalBigDecimal(data, "currentAmount");
        LocalDate deadline       = getOptionalDate(data, "deadline");

        SavingGoalUpdateRequest request = new SavingGoalUpdateRequest(
                title != null ? title : existing.title(),
                targetAmount != null ? targetAmount : existing.targetAmount(),
                currentAmount != null ? currentAmount : existing.currentAmount(),
                deadline != null ? deadline : existing.deadline()
        );

        SavingGoalResponse savingGoal = savingGoalService.updateSavingGoal(userId, savingGoalId, request);
        return success("Saving goal updated successfully.", savingGoal);
    }

    /**
     * Deletes a saving goal by its ID.
     *
     * <p>Requires: {@code savingGoalId}.</p>
     */
    private AiActionResult deleteSavingGoal(Long userId, Map<String, Object> data) {

        Long savingGoalId = getRequiredLong(data, "savingGoalId");
        savingGoalService.deleteSavingGoal(userId, savingGoalId);
        return success("Saving goal deleted successfully.", null);
    }


    // =========================================================
    // CATEGORY  (read-only)
    // =========================================================

    /**
     * Retrieves all available expense categories.
     *
     * <p>Returned as {@link CategoryResponse} DTOs; the entities' expense/budget
     * collections would otherwise recurse endlessly during JSON serialization.</p>
     */
    private AiActionResult getCategories() {

        List<CategoryResponse> categories = categoryService.getAllCategories();
        return success("Categories retrieved successfully.", categories);
    }

    /**
     * Retrieves a single category by its ID.
     *
     * <p>Requires: {@code categoryId}.</p>
     *
     * @throws IllegalArgumentException if no category exists with the given ID
     */
    private AiActionResult getCategory(Map<String, Object> data) {

        Long categoryId = getRequiredLong(data, "categoryId");

        CategoryEntity category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found with id: " + categoryId
                ));

        return success("Category retrieved successfully.", categoryMapper.toResponse(category));
    }


    // =========================================================
    // FINANCIAL ANALYSIS
    // =========================================================

    /**
     * Returns a financial summary (total income, expenses, and net balance)
     * for the given date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate}.</p>
     */
    private AiActionResult getFinancialSummary(Long userId, Map<String, Object> data) {

        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        return success(
                "Financial summary retrieved successfully.",
                financialAnalysisService.getFinancialSummary(userId, startDate, endDate)
        );
    }

    /**
     * Returns spending broken down by category for the given date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate}.</p>
     */
    private AiActionResult getCategorySpending(Long userId, Map<String, Object> data) {

        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        return success(
                "Category spending retrieved successfully.",
                financialAnalysisService.getCategorySpending(userId, startDate, endDate)
        );
    }

    /**
     * Returns spending for a single category within the given date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate},
     * and either {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult getCategorySpendingByCategory(Long userId, Map<String, Object> data) {

        Long categoryId     = resolveCategoryId(data);
        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        return success(
                "Category spending retrieved successfully.",
                financialAnalysisService.getCategorySpending(userId, categoryId, startDate, endDate)
        );
    }

    /**
     * Compares total expenses between two date periods.
     *
     * <p>Requires: {@code currentStartDate}, {@code currentEndDate},
     * {@code previousStartDate}, {@code previousEndDate}.</p>
     */
    private AiActionResult compareExpenses(Long userId, Map<String, Object> data) {

        LocalDate currentStartDate  = getRequiredDate(data, "currentStartDate");
        LocalDate currentEndDate    = getRequiredDate(data, "currentEndDate");
        LocalDate previousStartDate = getRequiredDate(data, "previousStartDate");
        LocalDate previousEndDate   = getRequiredDate(data, "previousEndDate");

        validateDateRange(currentStartDate, currentEndDate);
        validateDateRange(previousStartDate, previousEndDate);

        return success(
                "Expense comparison retrieved successfully.",
                financialAnalysisService.compareExpenses(
                        userId,
                        currentStartDate, currentEndDate,
                        previousStartDate, previousEndDate
                )
        );
    }

    /**
     * Compares total income between two date periods.
     *
     * <p>Requires: {@code currentStartDate}, {@code currentEndDate},
     * {@code previousStartDate}, {@code previousEndDate}.</p>
     */
    private AiActionResult compareIncome(Long userId, Map<String, Object> data) {

        LocalDate currentStartDate  = getRequiredDate(data, "currentStartDate");
        LocalDate currentEndDate    = getRequiredDate(data, "currentEndDate");
        LocalDate previousStartDate = getRequiredDate(data, "previousStartDate");
        LocalDate previousEndDate   = getRequiredDate(data, "previousEndDate");

        validateDateRange(currentStartDate, currentEndDate);
        validateDateRange(previousStartDate, previousEndDate);

        return success(
                "Income comparison retrieved successfully.",
                financialAnalysisService.compareIncome(
                        userId,
                        currentStartDate, currentEndDate,
                        previousStartDate, previousEndDate
                )
        );
    }

    /**
     * Analyzes budget utilization for a category in a given month.
     *
     * <p>Requires: {@code month}, {@code year},
     * and either {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult analyzeBudget(Long userId, Map<String, Object> data) {

        Long categoryId = resolveCategoryId(data);
        Integer month   = getRequiredInteger(data, "month");
        Integer year    = getRequiredInteger(data, "year");

        return success(
                "Budget analysis retrieved successfully.",
                financialAnalysisService.analyzeBudget(userId, categoryId, month, year)
        );
    }

    /**
     * Analyzes progress across all saving goals for the given user.
     */
    private AiActionResult analyzeSavingGoals(Long userId) {

        return success(
                "Saving goal analysis retrieved successfully.",
                financialAnalysisService.analyzeSavingGoals(userId)
        );
    }

    /**
     * Checks whether the user can afford a given amount based on current finances.
     *
     * <p>Requires: {@code amount}.</p>
     */
    private AiActionResult checkAffordability(Long userId, Map<String, Object> data) {

        BigDecimal amount = getRequiredBigDecimal(data, "amount");
        return success(
                "Affordability check completed.",
                financialAnalysisService.checkAffordability(userId, amount)
        );
    }

    /**
     * Projects month-end spending for a month and compares it against the budget.
     *
     * <p>Requires: {@code month}, {@code year}.</p>
     */
    private AiActionResult projectMonthEnd(Long userId, Map<String, Object> data) {

        Integer month = getRequiredInteger(data, "month");
        Integer year  = getRequiredInteger(data, "year");

        return success(
                "Month-end projection retrieved successfully.",
                financialAnalysisService.projectMonthEnd(userId, month, year)
        );
    }

    /**
     * Calculates the daily safe-to-spend amount for the current month.
     */
    private AiActionResult getSafeToSpend(Long userId) {

        return success(
                "Safe-to-spend amount retrieved successfully.",
                financialAnalysisService.getSafeToSpend(userId)
        );
    }

    /**
     * Retrieves budget alerts for the current month.
     */
    private AiActionResult getSpendingAlerts(Long userId) {

        return success(
                "Spending alerts retrieved successfully.",
                financialAnalysisService.getSpendingAlerts(userId)
        );
    }

    /**
     * Retrieves the largest expenses within a date range.
     *
     * <p>Requires: {@code startDate}, {@code endDate}.
     * Optional: {@code limit}, and either {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult getTopExpenses(Long userId, Map<String, Object> data) {

        LocalDate startDate = getRequiredDate(data, "startDate");
        LocalDate endDate   = getRequiredDate(data, "endDate");
        validateDateRange(startDate, endDate);

        Integer limit   = getOptionalInteger(data, "limit");
        Long categoryId = resolveOptionalCategoryId(data);

        return success(
                "Top expenses retrieved successfully.",
                financialAnalysisService.getTopExpenses(userId, startDate, endDate, limit, categoryId)
        );
    }

    /**
     * Retrieves monthly spending totals and the overall spending trend.
     *
     * <p>Optional: {@code months}, and either {@code categoryId} or {@code category} (name).</p>
     */
    private AiActionResult getSpendingTrend(Long userId, Map<String, Object> data) {

        Integer months  = getOptionalInteger(data, "months");
        Long categoryId = resolveOptionalCategoryId(data);

        return success(
                "Spending trend retrieved successfully.",
                financialAnalysisService.getSpendingTrend(userId, months, categoryId)
        );
    }


    // =========================================================
    // CATEGORY RESOLUTION
    // =========================================================

    /**
     * Resolves a category ID from the action data map.
     *
     * <p>Prefers an explicit {@code categoryId} field; falls back to looking up
     * the category by the {@code category} name field. This accommodates the AI's
     * natural tendency to provide human-readable names such as "food" or "transport"
     * rather than numeric IDs.</p>
     *
     * @param data action data map from the AI response
     * @return the resolved category ID
     * @throws IllegalArgumentException if neither field is present or the name is not found
     */
    private Long resolveCategoryId(Map<String, Object> data) {

        Object categoryIdValue = data.get("categoryId");

        if (categoryIdValue != null) {
            return convertToLong(categoryIdValue);
        }

        String categoryName = getRequiredString(data, "category");
        return findCategory(categoryName).getId();
    }

    /**
     * Resolves a category ID when {@code categoryId} or {@code category} (name)
     * is provided, otherwise returns {@code null}.
     *
     * @throws IllegalArgumentException if a provided category cannot be found
     */
    private Long resolveOptionalCategoryId(Map<String, Object> data) {

        if (data.get("categoryId") == null && getOptionalString(data, "category") == null) {
            return null;
        }

        return resolveCategoryId(data);
    }

    /**
     * Looks up a {@link CategoryEntity} by name (case-insensitive).
     *
     * @param categoryName the human-readable category name
     * @return the matching entity
     * @throws IllegalArgumentException if no category with that name exists
     */
    private CategoryEntity findCategory(String categoryName) {

        return categoryRepository.findByNameIgnoreCase(categoryName)
                .orElseThrow(() -> new IllegalArgumentException(
                        "I couldn't find the expense category: " + categoryName
                ));
    }

    /**
     * Parses a {@link PaymentMethod} enum value from the given string.
     *
     * @param value the raw string value from the AI response
     * @return the corresponding enum constant
     * @throws IllegalArgumentException if the value does not match any known payment method
     */
    private PaymentMethod parsePaymentMethod(String value) {

        try {
            return PaymentMethod.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid payment method: " + value);
        }
    }


    // =========================================================
    // DATA EXTRACTION HELPERS
    // =========================================================

    /**
     * Extracts a required {@link String} from the data map.
     *
     * @throws IllegalArgumentException if the field is absent or blank
     */
    private String getRequiredString(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null || value.toString().trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }

        return value.toString().trim();
    }

    /**
     * Extracts an optional {@link String} from the data map.
     *
     * @return the trimmed value, or {@code null} if the field is absent or blank
     */
    private String getOptionalString(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            return null;
        }

        String stringValue = value.toString().trim();
        return stringValue.isEmpty() ? null : stringValue;
    }

    /**
     * Extracts a required {@link BigDecimal} from the data map.
     *
     * @throws IllegalArgumentException if the field is absent or not a valid number
     */
    private BigDecimal getRequiredBigDecimal(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }

        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }

    /**
     * Extracts an optional {@link BigDecimal} from the data map.
     *
     * @return the parsed value, or {@code null} if the field is absent
     * @throws IllegalArgumentException if the field is present but not a valid number
     */
    private BigDecimal getOptionalBigDecimal(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            return null;
        }

        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }

    /**
     * Extracts a required {@link Long} from the data map.
     *
     * @throws IllegalArgumentException if the field is absent or not a valid long
     */
    private Long getRequiredLong(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }

        return convertToLong(value);
    }

    /**
     * Converts an arbitrary object to {@link Long} via its string representation.
     *
     * @throws IllegalArgumentException if the value cannot be parsed as a long
     */
    private Long convertToLong(Object value) {

        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value: " + value);
        }
    }

    /**
     * Extracts a required {@link Integer} from the data map.
     *
     * @throws IllegalArgumentException if the field is absent or not a valid integer
     */
    private Integer getRequiredInteger(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }

        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid integer.");
        }
    }

    /**
     * Extracts an optional {@link Integer} from the data map.
     *
     * @return the parsed integer, or {@code null} if the field is absent or blank
     * @throws IllegalArgumentException if the field is present but not a valid integer
     */
    private Integer getOptionalInteger(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null || value.toString().trim().isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid integer.");
        }
    }

    /**
     * Extracts a required {@link LocalDate} from the data map.
     *
     * <p>The value must be in {@code yyyy-MM-dd} format.</p>
     *
     * @throws IllegalArgumentException if the field is absent or cannot be parsed as a date
     */
    private LocalDate getRequiredDate(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null) {
            throw new IllegalArgumentException(field + " is required.");
        }

        try {
            return LocalDate.parse(value.toString());
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid date in yyyy-MM-dd format.");
        }
    }

    /**
     * Extracts an optional {@link LocalDate} from the data map.
     *
     * <p>The value must be in {@code yyyy-MM-dd} format if present.</p>
     *
     * @return the parsed date, or {@code null} if the field is absent or blank
     * @throws IllegalArgumentException if the field is present but cannot be parsed as a date
     */
    private LocalDate getOptionalDate(Map<String, Object> data, String field) {

        Object value = data.get(field);

        if (value == null || value.toString().trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(value.toString());
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid date in yyyy-MM-dd format.");
        }
    }


    // =========================================================
    // VALIDATION
    // =========================================================

    /**
     * Validates that {@code startDate} is not after {@code endDate}.
     *
     * @throws IllegalArgumentException if the date range is inverted
     */
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
    }


    // =========================================================
    // RESULT HELPERS
    // =========================================================

    /**
     * Constructs a successful {@link AiActionResult}.
     *
     * @param message human-readable success message
     * @param data    the payload to return (may be {@code null})
     */
    private AiActionResult success(String message, Object data) {

        return new AiActionResult(AiActionStatus.SUCCESS, message, data);
    }

    /**
     * Constructs a {@link AiActionResult} indicating that additional user input is required.
     *
     * @param message prompt to display to the user
     */
    private AiActionResult needsInput(String message) {

        return new AiActionResult(AiActionStatus.NEEDS_INPUT, message, null);
    }
}