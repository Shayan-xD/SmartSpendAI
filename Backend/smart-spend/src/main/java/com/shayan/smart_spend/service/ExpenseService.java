package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.ExpenseCreateRequest;
import com.shayan.smart_spend.api.request.ExpenseUpdateRequest;
import com.shayan.smart_spend.api.response.ExpenseResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides business operations related to user expenses.
 *
 * <p>This service handles creation, retrieval, updating, deletion,
 * searching, and filtering of expenses.</p>
 */
public interface ExpenseService {

    /**
     * Creates a new expense for a user.
     *
     * @param userId unique identifier of the user
     * @param request expense creation details
     * @return created expense
     */
    ExpenseResponse createExpense(
            Long userId,
            ExpenseCreateRequest request
    );

    /**
     * Retrieves an expense by its unique identifier.
     *
     * @param userId unique identifier of the user
     * @param expenseId unique identifier of the expense
     * @return expense information
     */
    ExpenseResponse getExpenseById(
            Long userId,
            Long expenseId
    );

    /**
     * Retrieves all expenses belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's expenses
     */
    List<ExpenseResponse> getAllExpenses(Long userId);

    /**
     * Updates an existing expense.
     *
     * @param userId unique identifier of the user
     * @param expenseId unique identifier of the expense
     * @param request updated expense details
     * @return updated expense
     */
    ExpenseResponse updateExpense(
            Long userId,
            Long expenseId,
            ExpenseUpdateRequest request
    );

    /**
     * Deletes an expense.
     *
     * @param userId unique identifier of the user
     * @param expenseId unique identifier of the expense
     */
    void deleteExpense(
            Long userId,
            Long expenseId
    );

    /**
     * Searches a user's expenses by title.
     *
     * @param userId unique identifier of the user
     * @param title title or part of the title to search for
     * @return matching expenses
     */
    List<ExpenseResponse> searchExpenses(
            Long userId,
            String title
    );

    /**
     * Retrieves expenses belonging to a specific category.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @return expenses belonging to the category
     */
    List<ExpenseResponse> getExpensesByCategory(
            Long userId,
            Long categoryId
    );

    /**
     * Retrieves expenses within a specified date range.
     *
     * @param userId unique identifier of the user
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return expenses within the specified range
     */
    List<ExpenseResponse> getExpensesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );
}