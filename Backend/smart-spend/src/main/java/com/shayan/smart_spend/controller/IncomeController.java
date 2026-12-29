package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.IncomeCreateRequest;
import com.shayan.smart_spend.api.request.IncomeUpdateRequest;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.IncomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for income-related operations.
 *
 * <p>Provides endpoints for creating, retrieving, searching,
 * updating, and deleting user income records.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    /**
     * Creates a new income record for a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param request income creation data
     * @return created income record
     */
    @PostMapping
    public ResponseEntity<IncomeResponse> createIncome(
            @CurrentUserId Long userId,
            @Valid @RequestBody IncomeCreateRequest request
    ) {
        return ResponseEntity.ok(
                incomeService.createIncome(
                        userId,
                        request
                )
        );
    }

    /**
     * Retrieves an income record by its ID.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param incomeId unique identifier of the income record
     * @return requested income record
     */
    @GetMapping("/{incomeId}")
    public ResponseEntity<IncomeResponse> getIncomeById(
            @CurrentUserId Long userId,
            @PathVariable Long incomeId
    ) {
        return ResponseEntity.ok(
                incomeService.getIncomeById(
                        userId,
                        incomeId
                )
        );
    }

    /**
     * Retrieves all income records belonging to a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return list of user income records
     */
    @GetMapping
    public ResponseEntity<List<IncomeResponse>> getAllIncomes(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(
                incomeService.getAllIncomes(userId)
        );
    }

    /**
     * Searches for income records by source.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param source source or partial source to search for
     * @return list of matching income records
     */
    @GetMapping("/search")
    public ResponseEntity<List<IncomeResponse>> searchIncomes(
            @CurrentUserId Long userId,
            @RequestParam String source
    ) {
        return ResponseEntity.ok(
                incomeService.searchIncomes(
                        userId,
                        source
                )
        );
    }

    /**
     * Retrieves income records within a specified date range.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return list of income records within the specified date range
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<IncomeResponse>> getIncomesByDateRange(
            @CurrentUserId Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(
                incomeService.getIncomesByDateRange(
                        userId,
                        startDate,
                        endDate
                )
        );
    }

    /**
     * Updates an existing income record.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param incomeId unique identifier of the income record
     * @param request income update data
     * @return updated income record
     */
    @PutMapping("/{incomeId}")
    public ResponseEntity<IncomeResponse> updateIncome(
            @CurrentUserId Long userId,
            @PathVariable Long incomeId,
            @Valid @RequestBody IncomeUpdateRequest request
    ) {
        return ResponseEntity.ok(
                incomeService.updateIncome(
                        userId,
                        incomeId,
                        request
                )
        );
    }

    /**
     * Deletes an existing income record.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param incomeId unique identifier of the income record
     * @return empty response
     */
    @DeleteMapping("/{incomeId}")
    public ResponseEntity<Void> deleteIncome(
            @CurrentUserId Long userId,
            @PathVariable Long incomeId
    ) {
        incomeService.deleteIncome(
                userId,
                incomeId
        );

        return ResponseEntity.noContent().build();
    }
}