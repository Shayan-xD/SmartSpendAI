package com.shayan.smart_spend.demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shayan.smart_spend.ai.entity.AiConversationEntity;
import com.shayan.smart_spend.ai.entity.MessageRole;
import com.shayan.smart_spend.ai.service.AiConversationService;
import com.shayan.smart_spend.demo.DemoPersona.DatedExpense;
import com.shayan.smart_spend.demo.DemoPersona.DatedIncome;
import com.shayan.smart_spend.entity.BudgetEntity;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.entity.ExpenseEntity;
import com.shayan.smart_spend.entity.IncomeEntity;
import com.shayan.smart_spend.entity.SavingGoalEntity;
import com.shayan.smart_spend.entity.UserEntity;
import com.shayan.smart_spend.repository.BudgetRepository;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.repository.ExpenseRepository;
import com.shayan.smart_spend.repository.IncomeRepository;
import com.shayan.smart_spend.repository.SavingGoalRepository;
import com.shayan.smart_spend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Fills the two demo accounts with six months of data ending today. Development only.
 *
 * <p>The table {@code demo_seed_state} (created in db/seed) remembers the last day that
 * was filled in for each user. A restart on the same day therefore adds nothing, and a
 * start on a later day adds only the days since. Existing records are never changed.</p>
 */
@Slf4j
@Component
@Profile("dev & !prod")
@RequiredArgsConstructor
public class DemoDataSeeder implements CommandLineRunner {

    private static final ZoneId USER_ZONE = ZoneId.of("Asia/Karachi");

    private static final String SHAYAN_EMAIL = "shayan@example.com";
    private static final String ALI_EMAIL = "ali@example.com";
    private static final String ALI_NAME = "Ali";
    private static final String ALI_PASSWORD = "ali123"; // development login only

    private static final String SALARY = "Salary";

    /**
     * Before this day a month has too little spending to size budgets from.
     */
    private static final int BUDGET_FROM_ACTUALS_DAY = 15;
    private static final int BUDGET_STEP = 500;

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final SavingGoalRepository savingGoalRepository;
    private final AiConversationService conversationService;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Seeds each account in its own transaction. A failure is logged, but never stops the app.
     */
    @Override
    public void run(String... args) {
        seedSafely(DemoPersona.juniorDeveloper(SHAYAN_EMAIL));
        seedSafely(DemoPersona.familyManager(ALI_EMAIL));
    }

    private void seedSafely(DemoPersona persona) {
        try {
            transactionTemplate.executeWithoutResult(status -> seed(persona));
        } catch (RuntimeException exception) {
            log.error("Demo data for {} was not added", persona.email(), exception);
        }
    }

    private void seed(DemoPersona persona) {
        LocalDate today = LocalDate.now(USER_ZONE);

        UserEntity user = userRepository.findByEmail(persona.email()).orElse(null);
        LocalDate seededThrough = user == null ? null : findSeededThrough(user.getId());

        if (seededThrough != null && !seededThrough.isBefore(today)) {
            log.info("Demo data for {} is up to date", persona.email());
            return;
        }

        boolean firstRun = seededThrough == null;
        if (firstRun && ALI_EMAIL.equals(persona.email())) {
            user = prepareAli(user);
        }
        if (user == null) {
            log.warn("Demo data skipped: {} does not exist", persona.email());
            return;
        }

        YearMonth currentMonth = YearMonth.from(today);
        LocalDate oldest = currentMonth.minusMonths(DemoPersona.MONTHS - 1L).atDay(1);
        LocalDate from = firstRun || seededThrough.isBefore(oldest)
                ? oldest
                : seededThrough.plusDays(1);

        Map<String, CategoryEntity> categories = categoryRepository.findAll()
                .stream()
                .collect(Collectors.toMap(CategoryEntity::getName, category -> category));

        int incomes = 0;
        int expenses = 0;
        for (int monthsAgo = DemoPersona.MONTHS - 1; monthsAgo >= 0; monthsAgo--) {
            YearMonth month = currentMonth.minusMonths(monthsAgo);
            incomes += addIncome(user, persona, month, monthsAgo, from, today);
            expenses += addExpenses(user, persona, categories, month, monthsAgo, from, today);
        }

        int budgets = addBudgets(user, persona, categories, today);
        int goals = firstRun ? addGoals(user, persona, today) : 0;
        int messages = firstRun ? addConversation(user, currentMonth, today) : 0;

        saveSeededThrough(user.getId(), today);

        log.info("Demo data added for {}: {} income, {} expenses, {} budgets, {} saving goals, {} chat messages",
                persona.email(), incomes, expenses, budgets, goals, messages);
    }

    /**
     * V2__seed_data.sql already adds this account under another name and password,
     * so it is normally updated here rather than created. Runs once per database.
     */
    private UserEntity prepareAli(UserEntity existing) {
        UserEntity ali = existing != null ? existing : new UserEntity();
        ali.setEmail(ALI_EMAIL);
        ali.setName(ALI_NAME);
        ali.setPassword(passwordEncoder.encode(ALI_PASSWORD));
        return userRepository.saveAndFlush(ali);
    }

    private int addIncome(
            UserEntity user,
            DemoPersona persona,
            YearMonth month,
            int monthsAgo,
            LocalDate from,
            LocalDate today
    ) {
        int added = 0;

        LocalDate payday = month.atDay(1);
        if (isBetween(payday, from, today)) {
            // A salary that is already recorded stays as it is; only a shortfall is topped up.
            BigDecimal recorded = incomeRepository
                    .findByUserIdAndIncomeDateBetween(user.getId(), payday, month.atEndOfMonth())
                    .stream()
                    .filter(income -> SALARY.equalsIgnoreCase(income.getSource()))
                    .map(IncomeEntity::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal missing = BigDecimal.valueOf(persona.salary()).subtract(recorded);

            if (missing.signum() > 0) {
                saveIncome(user, recorded.signum() == 0 ? SALARY : "Performance bonus", missing, payday);
                added++;
            }
        }

        for (DatedIncome income : persona.extraIncomeOf(month, monthsAgo)) {
            if (isBetween(income.date(), from, today)) {
                saveIncome(user, income.source(), income.amount(), income.date());
                added++;
            }
        }
        return added;
    }

    private void saveIncome(UserEntity user, String source, BigDecimal amount, LocalDate date) {
        IncomeEntity income = new IncomeEntity();
        income.setUser(user);
        income.setSource(source);
        income.setAmount(amount);
        income.setIncomeDate(date);
        incomeRepository.save(income);
    }

    private int addExpenses(
            UserEntity user,
            DemoPersona persona,
            Map<String, CategoryEntity> categories,
            YearMonth month,
            int monthsAgo,
            LocalDate from,
            LocalDate today
    ) {
        int added = 0;
        for (DatedExpense item : persona.expensesOf(month, monthsAgo)) {
            CategoryEntity category = categories.get(item.details().category());
            if (category == null || !isBetween(item.date(), from, today)) {
                continue;
            }
            ExpenseEntity expense = new ExpenseEntity();
            expense.setUser(user);
            expense.setCategory(category);
            expense.setTitle(item.details().title());
            expense.setAmount(item.amount());
            expense.setExpenseDate(item.date());
            expense.setPaymentMethod(item.details().method());
            expense.setNotes(item.details().notes());
            expenseRepository.save(expense);
            added++;
        }
        return added;
    }

    /**
     * Adds this month's budgets, sized from this month's spending so that some are
     * safely under, one is close to its limit and one is over. Existing budgets are kept.
     */
    private int addBudgets(
            UserEntity user,
            DemoPersona persona,
            Map<String, CategoryEntity> categories,
            LocalDate today
    ) {
        YearMonth month = YearMonth.from(today);
        int added = 0;

        for (DemoPersona.Budget plan : persona.budgets()) {
            CategoryEntity category = categories.get(plan.category());
            if (category == null || budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                    user.getId(), category.getId(), month.getMonthValue(), month.getYear())) {
                continue;
            }

            BigDecimal spending = today.getDayOfMonth() >= BUDGET_FROM_ACTUALS_DAY
                    ? expenseRepository.sumExpensesByCategory(
                            user.getId(), category.getId(), month.atDay(1), month.atEndOfMonth())
                    : persona.expensesOf(month, 0).stream()
                            .filter(item -> plan.category().equals(item.details().category()))
                            .map(DatedExpense::amount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

            BudgetEntity budget = new BudgetEntity();
            budget.setUser(user);
            budget.setCategory(category);
            budget.setMonth(month.getMonthValue());
            budget.setYear(month.getYear());
            budget.setMonthlyLimit(limitFor(spending, plan.usedPercent()));
            budgetRepository.save(budget);
            added++;
        }
        return added;
    }

    /**
     * Rounds to a natural-looking limit without crossing from under to over, or back.
     */
    private static BigDecimal limitFor(BigDecimal spending, int usedPercent) {
        BigDecimal step = BigDecimal.valueOf(BUDGET_STEP);
        return spending
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(usedPercent), 2, RoundingMode.HALF_UP)
                .divide(step, 0, usedPercent > 100 ? RoundingMode.DOWN : RoundingMode.UP)
                .max(BigDecimal.ONE)
                .multiply(step);
    }

    private int addGoals(UserEntity user, DemoPersona persona, LocalDate today) {
        for (DemoPersona.Goal plan : persona.goals()) {
            SavingGoalEntity goal = new SavingGoalEntity();
            goal.setUser(user);
            goal.setTitle(plan.title());
            goal.setTargetAmount(BigDecimal.valueOf(plan.target()));
            goal.setCurrentAmount(BigDecimal.valueOf(plan.saved()));
            goal.setDeadline(YearMonth.from(today).plusMonths(plan.monthsUntilDeadline()).atEndOfMonth());
            savingGoalRepository.save(goal);
        }
        return persona.goals().size();
    }

    /**
     * Adds a short chat, unless the user has already talked to the assistant.
     */
    private int addConversation(UserEntity user, YearMonth month, LocalDate today) {
        AiConversationEntity conversation = conversationService.getOrCreateConversation(user.getId());
        List<ExpenseEntity> expenses = expenseRepository.findTop5ByUserIdOrderByExpenseDateDescIdDesc(user.getId());
        if (!conversationService.getMessages(conversation).isEmpty() || expenses.isEmpty()) {
            return 0;
        }

        ExpenseEntity latest = expenses.getFirst();
        String amount = "Rs. " + "%,d".formatted(latest.getAmount().longValue());
        BigDecimal spent = expenseRepository.sumExpenses(user.getId(), month.atDay(1), today);

        conversationService.saveMessage(conversation, MessageRole.USER,
                "Spent %s on %s".formatted(amount.substring(4), latest.getTitle()));
        conversationService.saveMessage(conversation, MessageRole.ASSISTANT,
                "Done. Added expense of %s (%s).".formatted(amount, latest.getTitle()),
                expenseMetadata(latest));
        conversationService.saveMessage(conversation, MessageRole.USER,
                "How much have I spent this month?");
        conversationService.saveMessage(conversation, MessageRole.ASSISTANT,
                "You have spent Rs. %,d so far this month.".formatted(spent.longValue()));
        conversationService.saveMessage(conversation, MessageRole.USER, "Thanks!");
        conversationService.saveMessage(conversation, MessageRole.ASSISTANT, "You're welcome!");
        return 6;
    }

    /**
     * Same shape the assistant stores itself, so a follow-up like "change that to 600" works.
     */
    private String expenseMetadata(ExpenseEntity expense) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("action", "CREATE_EXPENSE");
        metadata.put("status", "SUCCESS");
        metadata.put("id", expense.getId());
        metadata.put("title", expense.getTitle());
        metadata.put("amount", expense.getAmount());
        metadata.put("category", expense.getCategory().getName());
        metadata.put("expenseDate", expense.getExpenseDate().toString());
        metadata.put("paymentMethod", expense.getPaymentMethod().name());
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    private LocalDate findSeededThrough(Long userId) {
        return jdbcTemplate
                .queryForList("SELECT seeded_through FROM demo_seed_state WHERE user_id = ?", LocalDate.class, userId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    private void saveSeededThrough(Long userId, LocalDate day) {
        // The user may have just been inserted by JPA in this transaction.
        userRepository.flush();
        jdbcTemplate.update("""
                INSERT INTO demo_seed_state (user_id, seeded_through)
                VALUES (?, ?)
                ON CONFLICT (user_id) DO UPDATE SET seeded_through = EXCLUDED.seeded_through
                """, userId, day);
    }

    private static boolean isBetween(LocalDate date, LocalDate from, LocalDate to) {
        return !date.isBefore(from) && !date.isAfter(to);
    }
}
