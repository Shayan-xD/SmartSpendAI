package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.ExpenseCreateRequest;
import com.shayan.smart_spend.api.request.ExpenseUpdateRequest;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.entity.ExpenseEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.ExpenseMapper;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.repository.ExpenseRepository;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementation of {@link ExpenseService}.
 *
 * <p>Handles expense-related business operations and coordinates
 * interactions between users, categories, expenses, and their
 * respective repositories.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseMapper expenseMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ExpenseResponse createExpense(
            Long userId,
            ExpenseCreateRequest request
    ) {
        UserEntity user = getUser(userId);
        CategoryEntity category = getCategory(request.categoryId());

        ExpenseEntity expense = expenseMapper.toEntity(request);

        expense.setUser(user);
        expense.setCategory(category);

        ExpenseEntity savedExpense = expenseRepository.save(expense);

        return expenseMapper.toResponse(savedExpense);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ExpenseResponse getExpenseById(
            Long userId,
            Long expenseId
    ) {
        ExpenseEntity expense = getUserExpense(
                userId,
                expenseId
        );

        return expenseMapper.toResponse(expense);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ExpenseResponse> getAllExpenses(Long userId) {

        getUser(userId);

        return expenseRepository.findByUserIdOrderByExpenseDateDescIdDesc(userId)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ExpenseResponse updateExpense(
            Long userId,
            Long expenseId,
            ExpenseUpdateRequest request
    ) {
        ExpenseEntity expense = getUserExpense(
                userId,
                expenseId
        );

        CategoryEntity category = getCategory(request.categoryId());

        expenseMapper.updateEntity(request, expense);
        expense.setCategory(category);

        return expenseMapper.toResponse(expense);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteExpense(
            Long userId,
            Long expenseId
    ) {
        ExpenseEntity expense = getUserExpense(
                userId,
                expenseId
        );

        expenseRepository.delete(expense);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ExpenseResponse> searchExpenses(
            Long userId,
            String title
    ) {
        getUser(userId);

        return expenseRepository
                .findByUserIdAndTitleContainingIgnoreCase(
                        userId,
                        title
                )
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ExpenseResponse> getExpensesByCategory(
            Long userId,
            Long categoryId
    ) {
        getUser(userId);
        getCategory(categoryId);

        return expenseRepository
                .findByUserIdAndCategoryId(
                        userId,
                        categoryId
                )
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ExpenseResponse> getExpensesByDateRange(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        getUser(userId);

        return expenseRepository
                .findByUserIdAndExpenseDateBetween(
                        userId,
                        startDate,
                        endDate
                )
                .stream()
                .map(expenseMapper::toResponse)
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
     * Retrieves a category by ID.
     *
     * @param categoryId unique identifier of the category
     * @return category entity
     * @throws RuntimeException if the category does not exist
     */
    private CategoryEntity getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with id: " + categoryId
                        )
                );
    }

    /**
     * Retrieves an expense belonging to a specific user.
     *
     * <p>Using both the expense ID and user ID prevents a user
     * from accessing another user's expense.</p>
     *
     * @param userId unique identifier of the user
     * @param expenseId unique identifier of the expense
     * @return expense entity
     * @throws RuntimeException if the expense does not exist
     *                           for the specified user
     */
    private ExpenseEntity getUserExpense(
            Long userId,
            Long expenseId
    ) {
        return expenseRepository
                .findByIdAndUserId(expenseId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Expense not found with id: " + expenseId
                        )
                );
    }
}