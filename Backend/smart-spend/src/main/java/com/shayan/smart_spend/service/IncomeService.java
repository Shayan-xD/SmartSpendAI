package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.request.IncomeCreateRequest;
import com.shayan.smart_spend.api.request.IncomeUpdateRequest;
import com.shayan.smart_spend.api.response.IncomeResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides business operations related to user income records.
 */
public interface IncomeService {

    /**
     * Creates a new income record for a user.
     *
     * @param userId unique identifier of the user
     * @param request income creation details
     * @return created income record
     */
    IncomeResponse createIncome(
            Long userId,
            IncomeCreateRequest request
    );

    /**
     * Retrieves an income record by its unique identifier.
     *
     * @param userId unique identifier of the user
     * @param incomeId unique identifier of the income record
     * @return income information
     */
    IncomeResponse getIncomeById(
            Long userId,
            Long incomeId
    );

    /**
     * Retrieves all income records belonging to a user.
     *
     * @param userId unique identifier of the user
     * @return list of user's income records
     */
    List<IncomeResponse> getAllIncomes(Long userId);

    /**
     * Updates an existing income record.
     *
     * @param userId unique identifier of the user
     * @param incomeId unique identifier of the income record
     * @param request updated income details
     * @return updated income record
     */
    IncomeResponse updateIncome(
            Long userId,
            Long incomeId,
            IncomeUpdateRequest request
    );

    /**
     * Deletes an income record.
     *
     * @param userId unique identifier of the user
     * @param incomeId unique identifier of the income record
     */
    void deleteIncome(
            Long userId,
            Long incomeId
    );

    /**
     * Searches income records by their source.
     *
     * @param userId unique identifier of the user
     * @param source income source to search for
     * @return matching income records
     */
    List<IncomeResponse> searchIncomes(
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
    List<IncomeResponse> getIncomesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );
}