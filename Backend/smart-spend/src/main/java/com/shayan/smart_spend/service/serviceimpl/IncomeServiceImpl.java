package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.IncomeCreateRequest;
import com.shayan.smart_spend.api.request.IncomeUpdateRequest;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.entity.IncomeEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.IncomeMapper;
import com.shayan.smart_spend.repository.IncomeRepository;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementation of {@link IncomeService}.
 *
 * <p>Handles income-related business operations and coordinates
 * interactions between users, income records, and repositories.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final IncomeMapper incomeMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public IncomeResponse createIncome(
            Long userId,
            IncomeCreateRequest request
    ) {
        UserEntity user = getUser(userId);

        IncomeEntity income = incomeMapper.toEntity(request);
        income.setUser(user);

        IncomeEntity savedIncome = incomeRepository.save(income);

        return incomeMapper.toResponse(savedIncome);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IncomeResponse getIncomeById(
            Long userId,
            Long incomeId
    ) {
        IncomeEntity income = getUserIncome(
                userId,
                incomeId
        );

        return incomeMapper.toResponse(income);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<IncomeResponse> getAllIncomes(Long userId) {

        getUser(userId);

        return incomeRepository.findByUserId(userId)
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public IncomeResponse updateIncome(
            Long userId,
            Long incomeId,
            IncomeUpdateRequest request
    ) {
        IncomeEntity income = getUserIncome(
                userId,
                incomeId
        );

        incomeMapper.updateEntity(request, income);

        return incomeMapper.toResponse(income);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteIncome(
            Long userId,
            Long incomeId
    ) {
        IncomeEntity income = getUserIncome(
                userId,
                incomeId
        );

        incomeRepository.delete(income);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<IncomeResponse> searchIncomes(
            Long userId,
            String source
    ) {
        getUser(userId);

        return incomeRepository
                .findByUserIdAndSourceContainingIgnoreCase(
                        userId,
                        source
                )
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<IncomeResponse> getIncomesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        getUser(userId);

        return incomeRepository
                .findByUserIdAndIncomeDateBetween(
                        userId,
                        startDate,
                        endDate
                )
                .stream()
                .map(incomeMapper::toResponse)
                .toList();
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId unique identifier of the user
     * @return user entity
     * @throws RuntimeException if the user does not exist
     */
    private UserEntity getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with id: " + userId
                        )
                );
    }

    /**
     * Retrieves an income record belonging to a specific user.
     *
     * <p>Checking both the income ID and user ID prevents a user
     * from accessing another user's income record.</p>
     *
     * @param userId unique identifier of the user
     * @param incomeId unique identifier of the income record
     * @return income entity
     * @throws RuntimeException if the income does not exist
     *                           for the specified user
     */
    private IncomeEntity getUserIncome(
            Long userId,
            Long incomeId
    ) {
        return incomeRepository
                .findByIdAndUserId(incomeId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Income not found with id: " + incomeId
                        )
                );
    }
}