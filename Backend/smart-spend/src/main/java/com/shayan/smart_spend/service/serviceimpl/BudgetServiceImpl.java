package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.request.BudgetCreateRequest;
import com.shayan.smart_spend.api.request.BudgetUpdateRequest;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.entity.BudgetEntity;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.exception.ConflictException;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.BudgetMapper;
import com.shayan.smart_spend.repository.BudgetRepository;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.repository.ExpenseRepository;
import com.shayan.smart_spend.repository.UserRepository;
import com.shayan.smart_spend.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of {@link BudgetService}.
 *
 * <p>Handles budget-related business operations and coordinates
 * interactions between users, categories, budgets, and repositories.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetMapper budgetMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public BudgetResponse createBudget(
            Long userId,
            BudgetCreateRequest request
    ) {
        UserEntity user = getUser(userId);
        CategoryEntity category = getCategory(request.categoryId());

        validateBudgetDoesNotExist(
                userId,
                request.categoryId(),
                request.month(),
                request.year()
        );

        BudgetEntity budget = budgetMapper.toEntity(request);

        budget.setUser(user);
        budget.setCategory(category);

        BudgetEntity savedBudget = budgetRepository.save(budget);

        return budgetMapper.toResponse(savedBudget);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BudgetResponse getBudgetById(
            Long userId,
            Long budgetId
    ) {
        BudgetEntity budget = getUserBudget(
                userId,
                budgetId
        );

        return buildBudgetResponse(budget);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<BudgetResponse> getAllBudgets(Long userId) {

        getUser(userId);

        return buildBudgetResponses(
                userId,
                budgetRepository.findByUserIdOrderByYearDescMonthDescIdAsc(userId)
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<BudgetResponse> getBudgetsByMonth(
            Long userId,
            Integer month,
            Integer year
    ) {
        getUser(userId);

        return buildBudgetResponses(
                userId,
                budgetRepository.findByUserIdAndMonthAndYear(
                        userId,
                        month,
                        year
                )
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BudgetResponse getBudgetByCategoryAndMonth(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    ) {
        getUser(userId);
        getCategory(categoryId);

        BudgetEntity budget = budgetRepository
                .findByUserIdAndCategoryIdAndMonthAndYear(
                        userId,
                        categoryId,
                        month,
                        year
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Budget not found for category: "
                                        + categoryId
                                        + ", month: "
                                        + month
                                        + ", year: "
                                        + year
                        )
                );

        return buildBudgetResponse(budget);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public BudgetResponse updateBudget(
            Long userId,
            Long budgetId,
            BudgetUpdateRequest request
    ) {
        BudgetEntity budget = getUserBudget(
                userId,
                budgetId
        );

        CategoryEntity category = getCategory(request.categoryId());

        budgetMapper.updateEntity(request, budget);
        budget.setCategory(category);

        return buildBudgetResponse(budget);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteBudget(
            Long userId,
            Long budgetId
    ) {
        BudgetEntity budget = getUserBudget(
                userId,
                budgetId
        );

        budgetRepository.delete(budget);
    }

    /**
     * Builds responses for several budgets, reading all their spending with one query.
     */
    private List<BudgetResponse> buildBudgetResponses(
            Long userId,
            List<BudgetEntity> budgets
    ) {
        if (budgets.isEmpty()) {
            return List.of();
        }

        List<YearMonth> months = budgets.stream()
                .map(budget -> YearMonth.of(budget.getYear(), budget.getMonth()))
                .sorted()
                .toList();

        Map<String, BigDecimal> spent = new HashMap<>();
        expenseRepository
                .getMonthlyCategoryTotals(
                        userId,
                        months.getFirst().atDay(1),
                        months.getLast().atEndOfMonth()
                )
                .forEach(row -> spent.put(
                        spendingKey((Long) row[0], (Integer) row[1], (Integer) row[2]),
                        (BigDecimal) row[3]
                ));

        return budgets.stream()
                .map(budget -> toResponse(
                        budget,
                        spent.getOrDefault(
                                spendingKey(budget.getCategory().getId(), budget.getYear(), budget.getMonth()),
                                BigDecimal.ZERO
                        )
                ))
                .toList();
    }

    private static String spendingKey(Long categoryId, Integer year, Integer month) {
        return categoryId + ":" + year + ":" + month;
    }

    /**
     * Builds a budget response containing the calculated
     * spending and remaining amounts.
     *
     * @param budget budget entity
     * @return budget response with calculated financial information
     */
    private BudgetResponse buildBudgetResponse(
            BudgetEntity budget
    ) {
        YearMonth yearMonth =
                YearMonth.of(
                        budget.getYear(),
                        budget.getMonth()
                );

        LocalDate startDate =
                yearMonth.atDay(1);

        LocalDate endDate =
                yearMonth.atEndOfMonth();

        BigDecimal amountSpent =
                expenseRepository.sumExpensesByCategory(
                        budget.getUser().getId(),
                        budget.getCategory().getId(),
                        startDate,
                        endDate
                );

        if (amountSpent == null) {
            amountSpent = BigDecimal.ZERO;
        }

        return toResponse(budget, amountSpent);
    }

    private BudgetResponse toResponse(
            BudgetEntity budget,
            BigDecimal amountSpent
    ) {
        BigDecimal remainingAmount =
                budget.getMonthlyLimit()
                        .subtract(amountSpent);

        BudgetResponse response =
                budgetMapper.toResponse(budget);

        return new BudgetResponse(
                response.id(),
                response.monthlyLimit(),
                response.month(),
                response.year(),
                response.categoryId(),
                response.categoryName(),
                amountSpent,
                remainingAmount,
                response.createdAt(),
                response.updatedAt()
        );
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId unique identifier of the user
     * @return user entity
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
     * Retrieves a budget belonging to a specific user.
     *
     * @param userId unique identifier of the user
     * @param budgetId unique identifier of the budget
     * @return budget entity
     */
    private BudgetEntity getUserBudget(
            Long userId,
            Long budgetId
    ) {
        return budgetRepository
                .findByIdAndUserId(budgetId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Budget not found with id: " + budgetId
                        )
                );
    }

    /**
     * Ensures that a user does not create multiple budgets
     * for the same category and month.
     *
     * @param userId unique identifier of the user
     * @param categoryId unique identifier of the category
     * @param month budget month
     * @param year budget year
     */
    private void validateBudgetDoesNotExist(
            Long userId,
            Long categoryId,
            Integer month,
            Integer year
    ) {
        if (budgetRepository
                .existsByUserIdAndCategoryIdAndMonthAndYear(
                        userId,
                        categoryId,
                        month,
                        year
                )) {

            throw new ConflictException(
                    "Budget already exists for this category and month."
            );
        }
    }
}