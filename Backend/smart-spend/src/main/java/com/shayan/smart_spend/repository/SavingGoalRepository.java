package com.shayan.smart_spend.repository;

import com.shayan.smart_spend.entity.SavingGoalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for performing database operations on saving goal entities.
 */
@Repository
public interface SavingGoalRepository
        extends JpaRepository<SavingGoalEntity, Long> {

    /**
     * Retrieves all saving goals belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's saving goals
     */
    List<SavingGoalEntity> findByUserId(Long userId);

    /**
     * Retrieves a saving goal belonging to a specific user.
     *
     * @param id unique identifier of the saving goal
     * @param userId unique identifier of the user
     * @return matching saving goal if found
     */
    Optional<SavingGoalEntity> findByIdAndUserId(
            Long id,
            Long userId
    );
}