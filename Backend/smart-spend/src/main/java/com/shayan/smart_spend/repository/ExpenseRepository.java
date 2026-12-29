package com.shayan.smart_spend.repository;

import com.shayan.smart_spend.entity.ExpenseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for performing database operations on expense entities.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    /**
     * Retrieves all expenses belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's expenses
     */
    List<ExpenseEntity> findByUserId(Long userId);

    /**
     * Retrieves an expense by its ID only if it belongs to the specified user.
     *
     * @param id unique identifier of the expense
     * @param userId unique identifier of the user
     * @return matching expense, if found
     */
    Optional<ExpenseEntity> findByIdAndUserId(
            Long id,
            Long userId
    );

    /**
     * Searches a user's expenses by title, ignoring case.
     *
     * @param userId unique identifier of the user
     * @param title title or part of the title
     * @return matching expenses
     */
    List<ExpenseEntity> findByUserIdAndTitleContainingIgnoreCase(
            Long userId,
            String title
    );

    /**
     * Retrieves expenses belonging to a specific category for a user.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @return matching expenses
     */
    List<ExpenseEntity> findByUserIdAndCategoryId(
            Long userId,
            Long categoryId
    );

    /**
     * Retrieves expenses for a user within a specified date range.
     *
     * @param userId unique identifier of the user
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return expenses within the specified date range
     */
    List<ExpenseEntity> findByUserIdAndExpenseDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM ExpenseEntity e
        WHERE e.user.id = :userId
          AND e.expenseDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumExpenses(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM ExpenseEntity e
        WHERE e.user.id = :userId
          AND e.category.id = :categoryId
          AND e.expenseDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumExpensesByCategory(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Sums a user's expenses across several categories within a date range.
     *
     * <p>Callers must not pass an empty category list.</p>
     *
     * @param userId unique identifier of the user
     * @param categoryIds categories to include
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return total amount, or zero if there are no matching expenses
     */
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM ExpenseEntity e
        WHERE e.user.id = :userId
          AND e.category.id IN :categoryIds
          AND e.expenseDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumExpensesByCategories(
            @Param("userId") Long userId,
            @Param("categoryIds") List<Long> categoryIds,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Retrieves a user's largest expenses within a date range, largest first.
     * The page size limits how many are returned.
     */
    List<ExpenseEntity> findByUserIdAndExpenseDateBetweenOrderByAmountDescExpenseDateDesc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    /**
     * Retrieves a user's largest expenses in one category within a date range,
     * largest first. The page size limits how many are returned.
     */
    List<ExpenseEntity> findByUserIdAndCategoryIdAndExpenseDateBetweenOrderByAmountDescExpenseDateDesc(
            Long userId,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    long countByUserIdAndCategoryIdAndExpenseDateBetween(
            Long userId,
            Long categoryId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
        SELECT e.category.id,
               e.category.name,
               COALESCE(SUM(e.amount), 0),
               COUNT(e.id)
        FROM ExpenseEntity e
        WHERE e.user.id = :userId
          AND e.expenseDate BETWEEN :startDate AND :endDate
        GROUP BY e.category.id, e.category.name
        ORDER BY SUM(e.amount) DESC
        """)
    List<Object[]> getCategorySpending(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}