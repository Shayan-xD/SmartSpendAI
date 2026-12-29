package com.shayan.smart_spend.repository;

import com.shayan.smart_spend.entity.BudgetEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for performing database operations on budget entities.
 */
@Repository
public interface BudgetRepository extends JpaRepository<BudgetEntity, Long> {

    /**
     * Retrieves all budgets belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's budgets
     */
    List<BudgetEntity> findByUserId(Long userId);

    /**
     * Retrieves all budgets belonging to a user with their categories, newest month first.
     *
     * @param userId unique identifier of the user
     * @return list of user's budgets
     */
    @EntityGraph(attributePaths = "category")
    List<BudgetEntity> findByUserIdOrderByYearDescMonthDescIdAsc(Long userId);

    /**
     * Retrieves a budget belonging to a specific user.
     *
     * @param id unique identifier of the budget
     * @param userId unique identifier of the user
     * @return matching budget if found
     */
    Optional<BudgetEntity> findByIdAndUserId(
            Long id,
            Long userId
    );

    /**
     * Retrieves all budgets for a user in a specific month and year.
     *
     * @param userId unique identifier of the user
     * @param month budget month
     * @param year budget year
     * @return list of budgets
     */
    @EntityGraph(attributePaths = "category")
    List<BudgetEntity> findByUserIdAndMonthAndYear(
            Long userId,
            Integer month,
            Integer year
    );

    /**
     * Retrieves a budget for a specific user, category, month, and year.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @param month budget month
     * @param year budget year
     * @return matching budget if found
     */
    Optional<BudgetEntity> findByUserIdAndCategoryIdAndMonthAndYear(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    );

    /**
     * Checks whether a budget already exists for a user,
     * category, month, and year.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @param month budget month
     * @param year budget year
     * @return true if a matching budget exists
     */
    boolean existsByUserIdAndCategoryIdAndMonthAndYear(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    );
}