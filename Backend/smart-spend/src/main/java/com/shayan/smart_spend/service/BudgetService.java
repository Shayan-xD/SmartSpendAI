package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.BudgetCreateRequest;
import com.shayan.smart_spend.api.request.BudgetUpdateRequest;
import com.shayan.smart_spend.api.response.BudgetResponse;

import java.util.List;

/**
 * Provides business operations related to user budgets.
 *
 * <p>A budget represents the maximum amount a user intends to spend
 * for a specific category during a particular month and year.</p>
 */
public interface BudgetService {

    /**
     * Creates a new budget for a user.
     *
     * @param userId unique identifier of the user
     * @param request budget creation details
     * @return created budget
     */
    BudgetResponse createBudget(
            Long userId,
            BudgetCreateRequest request
    );

    /**
     * Retrieves a budget by its unique identifier.
     *
     * @param userId unique identifier of the user
     * @param budgetId unique identifier of the budget
     * @return budget information
     */
    BudgetResponse getBudgetById(
            Long userId,
            Long budgetId
    );

    /**
     * Retrieves all budgets belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's budgets
     */
    List<BudgetResponse> getAllBudgets(Long userId);

    /**
     * Retrieves budgets for a specific month and year.
     *
     * @param userId unique identifier of the user
     * @param month month of the budget
     * @param year year of the budget
     * @return matching budgets
     */
    List<BudgetResponse> getBudgetsByMonth(
            Long userId,
            Integer month,
            Integer year
    );

    /**
     * Retrieves a user's budget for a specific category and month.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @param month month of the budget
     * @param year year of the budget
     * @return matching budget
     */
    BudgetResponse getBudgetByCategoryAndMonth(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    );

    /**
     * Updates an existing budget.
     *
     * @param userId unique identifier of the user
     * @param budgetId unique identifier of the budget
     * @param request updated budget details
     * @return updated budget
     */
    BudgetResponse updateBudget(
            Long userId,
            Long budgetId,
            BudgetUpdateRequest request
    );

    /**
     * Deletes a budget.
     *
     * @param userId unique identifier of the user
     * @param budgetId unique identifier of the budget
     */
    void deleteBudget(
            Long userId,
            Long budgetId
    );
}