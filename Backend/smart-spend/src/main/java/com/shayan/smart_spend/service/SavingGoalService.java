package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.SavingGoalResponse;

import java.util.List;

/**
 * Provides business operations related to user saving goals.
 *
 * <p>A saving goal represents a financial target that a user
 * intends to achieve by a specified deadline.</p>
 */
public interface SavingGoalService {

    /**
     * Creates a new saving goal for a user.
     *
     * @param userId unique identifier of the user
     * @param request saving goal creation details
     * @return created saving goal
     */
    SavingGoalResponse createSavingGoal(
            Long userId,
            SavingGoalCreateRequest request
    );

    /**
     * Retrieves a saving goal by its unique identifier.
     *
     * @param userId unique identifier of the user
     * @param savingGoalId unique identifier of the saving goal
     * @return saving goal information
     */
    SavingGoalResponse getSavingGoalById(
            Long userId,
            Long savingGoalId
    );

    /**
     * Retrieves all saving goals belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's saving goals
     */
    List<SavingGoalResponse> getAllSavingGoals(Long userId);

    /**
     * Updates an existing saving goal.
     *
     * @param userId unique identifier of the user
     * @param savingGoalId unique identifier of the saving goal
     * @param request updated saving goal details
     * @return updated saving goal
     */
    SavingGoalResponse updateSavingGoal(
            Long userId,
            Long savingGoalId,
            SavingGoalUpdateRequest request
    );

    /**
     * Deletes a saving goal.
     *
     * @param userId unique identifier of the user
     * @param savingGoalId unique identifier of the saving goal
     */
    void deleteSavingGoal(
            Long userId,
            Long savingGoalId
    );
}