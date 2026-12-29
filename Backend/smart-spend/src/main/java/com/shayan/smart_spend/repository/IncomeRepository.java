package com.shayan.smart_spend.repository;

import com.shayan.smart_spend.entity.IncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for performing database operations on income entities.
 */
@Repository
public interface IncomeRepository extends JpaRepository<IncomeEntity, Long> {

    /**
     * Retrieves all income records belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's income records
     */
    List<IncomeEntity> findByUserId(Long userId);

    /**
     * Retrieves a user's five newest income records.
     */
    List<IncomeEntity> findTop5ByUserIdOrderByIncomeDateDescIdDesc(Long userId);

    /**
     * Adds up everything a user has ever earned.
     */
    @Query("""
        SELECT COALESCE(SUM(i.amount), 0)
        FROM IncomeEntity i
        WHERE i.user.id = :userId
        """)
    BigDecimal sumAllIncome(@Param("userId") Long userId);

    /**
     * Totals a user's income per calendar month.
     *
     * @return rows of year, month, amount; months without income are absent
     */
    @Query("""
        SELECT YEAR(i.incomeDate), MONTH(i.incomeDate), SUM(i.amount)
        FROM IncomeEntity i
        WHERE i.user.id = :userId
          AND i.incomeDate BETWEEN :startDate AND :endDate
        GROUP BY YEAR(i.incomeDate), MONTH(i.incomeDate)
        """)
    List<Object[]> getMonthlyTotals(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Retrieves an income record belonging to a specific user.
     *
     * @param id unique identifier of the income record
     * @param userId unique identifier of the user
     * @return matching income record if found
     */
    Optional<IncomeEntity> findByIdAndUserId(
            Long id,
            Long userId
    );

    /**
     * Searches income records by source for a specific user.
     *
     * @param userId unique identifier of the user
     * @param source income source to search for
     * @return matching income records
     */
    List<IncomeEntity> findByUserIdAndSourceContainingIgnoreCase(
            Long userId,
            String source
    );

    /**
     * Retrieves income records within a specified date range.
     *
     * @param userId unique identifier of the user
     * @param startDate beginning of the date range
     * @param endDate end of the date range
     * @return income records within the specified range
     */
    List<IncomeEntity> findByUserIdAndIncomeDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(i.amount), 0)
        FROM IncomeEntity i
        WHERE i.user.id = :userId
          AND i.incomeDate BETWEEN :startDate AND :endDate
        """)
    BigDecimal sumIncome(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


}