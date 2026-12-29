package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.BudgetCreateRequest;
import com.shayan.smart_spend.api.request.BudgetUpdateRequest;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for budget-related operations.
 *
 * <p>Provides endpoints for creating, retrieving, updating,
 * and deleting user budgets.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    /**
     * Creates a new budget for a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param request budget creation data
     * @return created budget
     */
    @PostMapping
    public ResponseEntity<BudgetResponse> createBudget(
            @CurrentUserId Long userId,
            @Valid @RequestBody BudgetCreateRequest request
    ) {
        return ResponseEntity.ok(
                budgetService.createBudget(
                        userId,
                        request
                )
        );
    }

    /**
     * Retrieves a budget by its ID.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param budgetId unique identifier of the budget
     * @return requested budget
     */
    @GetMapping("/{budgetId}")
    public ResponseEntity<BudgetResponse> getBudgetById(
            @CurrentUserId Long userId,
            @PathVariable Long budgetId
    ) {
        return ResponseEntity.ok(
                budgetService.getBudgetById(
                        userId,
                        budgetId
                )
        );
    }

    /**
     * Retrieves all budgets belonging to a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return list of user budgets
     */
    @GetMapping
    public ResponseEntity<List<BudgetResponse>> getAllBudgets(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(
                budgetService.getAllBudgets(userId)
        );
    }

    /**
     * Retrieves all budgets belonging to a user
     * for a specific month and year.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param month budget month
     * @param year budget year
     * @return list of budgets for the specified month
     */
    @GetMapping("/month")
    public ResponseEntity<List<BudgetResponse>> getBudgetsByMonth(
            @CurrentUserId Long userId,
            @RequestParam Integer month,
            @RequestParam Integer year
    ) {
        return ResponseEntity.ok(
                budgetService.getBudgetsByMonth(
                        userId,
                        month,
                        year
                )
        );
    }

    /**
     * Retrieves a budget for a specific category and month.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param categoryId unique identifier of the category
     * @param month budget month
     * @param year budget year
     * @return budget for the specified category and month
     */
    @GetMapping("/category")
    public ResponseEntity<BudgetResponse> getBudgetByCategoryAndMonth(
            @CurrentUserId Long userId,
            @RequestParam Long categoryId,
            @RequestParam Integer month,
            @RequestParam Integer year
    ) {
        return ResponseEntity.ok(
                budgetService.getBudgetByCategoryAndMonth(
                        userId,
                        categoryId,
                        month,
                        year
                )
        );
    }

    /**
     * Updates an existing budget.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param budgetId unique identifier of the budget
     * @param request budget update data
     * @return updated budget
     */
    @PutMapping("/{budgetId}")
    public ResponseEntity<BudgetResponse> updateBudget(
            @CurrentUserId Long userId,
            @PathVariable Long budgetId,
            @Valid @RequestBody BudgetUpdateRequest request
    ) {
        return ResponseEntity.ok(
                budgetService.updateBudget(
                        userId,
                        budgetId,
                        request
                )
        );
    }

    /**
     * Deletes an existing budget.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param budgetId unique identifier of the budget
     * @return empty response
     */
    @DeleteMapping("/{budgetId}")
    public ResponseEntity<Void> deleteBudget(
            @CurrentUserId Long userId,
            @PathVariable Long budgetId
    ) {
        budgetService.deleteBudget(
                userId,
                budgetId
        );

        return ResponseEntity.noContent().build();
    }
}