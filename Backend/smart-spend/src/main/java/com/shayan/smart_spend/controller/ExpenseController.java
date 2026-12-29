package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.ExpenseCreateRequest;
import com.shayan.smart_spend.api.request.ExpenseUpdateRequest;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for expense-related operations.
 *
 * <p>Provides endpoints for creating, retrieving, searching,
 * updating, and deleting user expenses.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    /**
     * Creates a new expense for a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param request expense creation data
     * @return created expense
     */
    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @CurrentUserId Long userId,
            @Valid @RequestBody ExpenseCreateRequest request
    ) {
        return ResponseEntity.ok(
                expenseService.createExpense(
                        userId,
                        request
                )
        );
    }

    /**
     * Retrieves an expense by its ID.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param expenseId unique identifier of the expense
     * @return requested expense
     */
    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @CurrentUserId Long userId,
            @PathVariable Long expenseId
    ) {
        return ResponseEntity.ok(
                expenseService.getExpenseById(
                        userId,
                        expenseId
                )
        );
    }

    /**
     * Retrieves all expenses belonging to a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return list of user expenses
     */
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(
                expenseService.getAllExpenses(userId)
        );
    }

    /**
     * Searches for expenses by title.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param title title or partial title to search for
     * @return list of matching expenses
     */
    @GetMapping("/search")
    public ResponseEntity<List<ExpenseResponse>> searchExpenses(
            @CurrentUserId Long userId,
            @RequestParam String title
    ) {
        return ResponseEntity.ok(
                expenseService.searchExpenses(
                        userId,
                        title
                )
        );
    }

    /**
     * Retrieves expenses belonging to a specific category.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param categoryId unique identifier of the category
     * @return list of expenses for the specified category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByCategory(
            @CurrentUserId Long userId,
            @PathVariable Long categoryId
    ) {
        return ResponseEntity.ok(
                expenseService.getExpensesByCategory(
                        userId,
                        categoryId
                )
        );
    }

    /**
     * Retrieves expenses within a specified date range.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return list of expenses within the specified date range
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByDateRange(
            @CurrentUserId Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(
                expenseService.getExpensesByDateRange(
                        userId,
                        startDate,
                        endDate
                )
        );
    }

    /**
     * Updates an existing expense.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param expenseId unique identifier of the expense
     * @param request expense update data
     * @return updated expense
     */
    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @CurrentUserId Long userId,
            @PathVariable Long expenseId,
            @Valid @RequestBody ExpenseUpdateRequest request
    ) {
        return ResponseEntity.ok(
                expenseService.updateExpense(
                        userId,
                        expenseId,
                        request
                )
        );
    }

    /**
     * Deletes an existing expense.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param expenseId unique identifier of the expense
     * @return empty response
     */
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(
            @CurrentUserId Long userId,
            @PathVariable Long expenseId
    ) {
        expenseService.deleteExpense(
                userId,
                expenseId
        );

        return ResponseEntity.noContent().build();
    }
}