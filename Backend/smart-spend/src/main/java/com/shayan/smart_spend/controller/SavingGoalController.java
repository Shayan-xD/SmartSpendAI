package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.SavingGoalResponse;
import com.shayan.smart_spend.security.CurrentUserId;
import com.shayan.smart_spend.service.SavingGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for saving-goal-related operations.
 *
 * <p>Provides endpoints for creating, retrieving, updating,
 * and deleting user saving goals.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/saving-goals")
public class SavingGoalController {

    private final SavingGoalService savingGoalService;

    /**
     * Creates a new saving goal for a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param request saving goal creation data
     * @return created saving goal
     */
    @PostMapping
    public ResponseEntity<SavingGoalResponse> createSavingGoal(
            @CurrentUserId Long userId,
            @Valid @RequestBody SavingGoalCreateRequest request
    ) {
        return ResponseEntity.ok(
                savingGoalService.createSavingGoal(
                        userId,
                        request
                )
        );
    }

    /**
     * Retrieves a saving goal by its ID.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param savingGoalId unique identifier of the saving goal
     * @return requested saving goal
     */
    @GetMapping("/{savingGoalId}")
    public ResponseEntity<SavingGoalResponse> getSavingGoalById(
            @CurrentUserId Long userId,
            @PathVariable Long savingGoalId
    ) {
        return ResponseEntity.ok(
                savingGoalService.getSavingGoalById(
                        userId,
                        savingGoalId
                )
        );
    }

    /**
     * Retrieves all saving goals belonging to a user.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @return list of user saving goals
     */
    @GetMapping
    public ResponseEntity<List<SavingGoalResponse>> getAllSavingGoals(
            @CurrentUserId Long userId
    ) {
        return ResponseEntity.ok(
                savingGoalService.getAllSavingGoals(userId)
        );
    }

    /**
     * Updates an existing saving goal.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param savingGoalId unique identifier of the saving goal
     * @param request saving goal update data
     * @return updated saving goal
     */
    @PutMapping("/{savingGoalId}")
    public ResponseEntity<SavingGoalResponse> updateSavingGoal(
            @CurrentUserId Long userId,
            @PathVariable Long savingGoalId,
            @Valid @RequestBody SavingGoalUpdateRequest request
    ) {
        return ResponseEntity.ok(
                savingGoalService.updateSavingGoal(
                        userId,
                        savingGoalId,
                        request
                )
        );
    }

    /**
     * Deletes an existing saving goal.
     *
     * @param userId ID of the authenticated user, taken from the JWT
     * @param savingGoalId unique identifier of the saving goal
     * @return empty response
     */
    @DeleteMapping("/{savingGoalId}")
    public ResponseEntity<Void> deleteSavingGoal(
            @CurrentUserId Long userId,
            @PathVariable Long savingGoalId
    ) {
        savingGoalService.deleteSavingGoal(
                userId,
                savingGoalId
        );

        return ResponseEntity.noContent().build();
    }
}