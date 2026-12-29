package com.shayan.smart_spend.demo;

import com.shayan.smart_spend.entity.enumarated.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.BANK_TRANSFER;
import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.CASH;
import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.CREDIT_CARD;
import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.DEBIT_CARD;
import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.MOBILE_WALLET;
import static com.shayan.smart_spend.entity.enumarated.PaymentMethod.ONLINE_PAYMENT;

/**
 * The financial life of one demo user, in PKR.
 *
 * <p>Nothing here has a fixed date. Records are placed by how many months ago they
 * happened (0 = this month) and on which day.</p>
 *
 * @param email         account the data belongs to
 * @param salary        monthly salary
 * @param everyMonth    expenses that repeat each month
 * @param oneOffs       expenses that happen in a single month
 * @param extraIncome   income besides the salary
 * @param monthlyFactor scales the variable monthly expenses, indexed by months ago
 * @param budgets       budgets for the current month
 * @param goals         saving goals
 */
record DemoPersona(
        String email,
        int salary,
        List<Expense> everyMonth,
        List<Expense> oneOffs,
        List<Income> extraIncome,
        double[] monthlyFactor,
        List<Budget> budgets,
        List<Goal> goals
) {

    static final int MONTHS = 6;
    static final int EVERY_MONTH = -1;

    /**
     * @param fixed true for amounts that never vary, such as rent
     */
    record Expense(int monthsAgo, int day, String title, int amount, String category,
                   PaymentMethod method, String notes, boolean fixed) {
    }

    record Income(int monthsAgo, int day, String source, int amount) {
    }

    /**
     * @param usedPercent roughly how much of the budget this month's spending should use
     */
    record Budget(String category, int usedPercent) {
    }

    record Goal(String title, int target, int saved, int monthsUntilDeadline) {
    }

    record DatedExpense(LocalDate date, Expense details, BigDecimal amount) {
    }

    record DatedIncome(LocalDate date, String source, BigDecimal amount) {
    }

    /**
     * All expenses of one month, oldest first.
     */
    List<DatedExpense> expensesOf(YearMonth month, int monthsAgo) {
        return Stream.concat(
                        everyMonth.stream(),
                        oneOffs.stream().filter(expense -> expense.monthsAgo() == monthsAgo)
                )
                .map(expense -> new DatedExpense(
                        dayOf(month, expense.day()),
                        expense,
                        amountOf(expense, monthsAgo)
                ))
                .sorted(Comparator.comparing(DatedExpense::date))
                .toList();
    }

    /**
     * Income of one month besides the salary.
     */
    List<DatedIncome> extraIncomeOf(YearMonth month, int monthsAgo) {
        return extraIncome.stream()
                .filter(income -> income.monthsAgo() == monthsAgo)
                .map(income -> new DatedIncome(
                        dayOf(month, income.day()),
                        income.source(),
                        BigDecimal.valueOf(income.amount())
                ))
                .toList();
    }

    private BigDecimal amountOf(Expense expense, int monthsAgo) {
        if (expense.fixed() || expense.monthsAgo() != EVERY_MONTH) {
            return BigDecimal.valueOf(expense.amount());
        }
        // The day nudges each amount a little, so repeated entries don't look copied.
        double factor = monthlyFactor[monthsAgo] * (0.94 + (expense.day() * 7 + monthsAgo * 5) % 13 / 100.0);
        return BigDecimal.valueOf(Math.max(10, Math.round(expense.amount() * factor / 10) * 10));
    }

    private static LocalDate dayOf(YearMonth month, int day) {
        return month.atDay(Math.min(day, month.lengthOfMonth()));
    }

    private static Expense monthly(int day, String title, int amount, String category, PaymentMethod method) {
        return new Expense(EVERY_MONTH, day, title, amount, category, method, null, false);
    }

    private static Expense fixed(int day, String title, int amount, String category, PaymentMethod method, String notes) {
        return new Expense(EVERY_MONTH, day, title, amount, category, method, notes, true);
    }

    private static Expense once(int monthsAgo, int day, String title, int amount, String category,
                                PaymentMethod method, String notes) {
        return new Expense(monthsAgo, day, title, amount, category, method, notes, false);
    }

    /**
     * A junior developer renting a room: modest salary, small everyday spending.
     */
    static DemoPersona juniorDeveloper(String email) {
        return new DemoPersona(
                email,
                95_000,
                List.of(
                        fixed(3, "Room rent - Johar Town", 22_000, "Bills", BANK_TRANSFER, "Shared flat"),
                        fixed(8, "StormFiber internet", 2_800, "Bills", ONLINE_PAYMENT, null),
                        fixed(5, "Jazz monthly package", 1_200, "Bills", MOBILE_WALLET, null),
                        monthly(10, "Electricity bill - LESCO", 6_400, "Bills", MOBILE_WALLET),
                        monthly(4, "Groceries - Imtiaz", 6_500, "Food", DEBIT_CARD),
                        monthly(6, "Foodpanda dinner", 1_450, "Food", ONLINE_PAYMENT),
                        monthly(9, "Office lunch", 650, "Food", CASH),
                        monthly(13, "Chai and samosas", 280, "Food", CASH),
                        monthly(14, "Foodpanda biryani", 1_150, "Food", ONLINE_PAYMENT),
                        monthly(17, "Office lunch", 720, "Food", CASH),
                        monthly(19, "Cheezious with friends", 1_900, "Food", DEBIT_CARD),
                        monthly(22, "Fruit and vegetables", 1_350, "Food", CASH),
                        monthly(26, "Foodpanda dinner", 1_580, "Food", ONLINE_PAYMENT),
                        monthly(30, "Office lunch", 600, "Food", CASH),
                        monthly(7, "Bike petrol - PSO", 2_200, "Fuel", CASH),
                        monthly(17, "Bike petrol - Shell", 2_100, "Fuel", CASH),
                        monthly(27, "Bike petrol - PSO", 2_250, "Fuel", CASH),
                        monthly(9, "Careem ride", 650, "Travel", MOBILE_WALLET),
                        monthly(21, "Yango ride to Gulberg", 540, "Travel", CASH),
                        monthly(28, "Metro bus card top-up", 400, "Travel", CASH),
                        fixed(2, "Spotify Premium", 349, "Entertainment", DEBIT_CARD, null),
                        monthly(20, "Cinema - Universal Cinemas", 1_700, "Entertainment", DEBIT_CARD),
                        monthly(12, "Pharmacy - Servaid", 950, "Healthcare", CASH),
                        monthly(16, "T-shirts - Outfitters", 3_400, "Shopping", DEBIT_CARD)
                ),
                List.of(
                        once(0, 11, "Programming books - Readings", 2_900, "Shopping", DEBIT_CARD, "Spring Boot and system design"),
                        once(0, 15, "Birthday gift for Ammi", 4_500, "Shopping", DEBIT_CARD, null),
                        once(0, 18, "Winter hoodie - Breakout", 4_200, "Shopping", DEBIT_CARD, "Winter sale"),
                        once(0, 23, "Dentist check-up", 3_500, "Healthcare", CASH, null),
                        once(0, 24, "BBQ night - Lakshmi Chowk", 2_400, "Food", CASH, "Split with flatmates"),
                        once(0, 25, "Badminton court booking", 1_200, "Entertainment", MOBILE_WALLET, null),
                        once(0, 29, "Chai and paratha - Quetta Cafe", 450, "Food", CASH, null),
                        once(1, 15, "Winter jacket - Outfitters", 7_500, "Shopping", DEBIT_CARD, null),
                        once(1, 23, "Daewoo bus to Islamabad", 3_600, "Travel", ONLINE_PAYMENT, "Weekend trip"),
                        once(2, 11, "Phone screen repair - Hafeez Centre", 12_500, "Shopping", CASH, null),
                        once(3, 12, "Hunza trip", 19_000, "Travel", BANK_TRANSFER, "Transport and hotel share"),
                        once(3, 18, "Second-hand Dell monitor", 27_500, "Shopping", CASH, "For working from home"),
                        once(4, 20, "Bike service and new tyre", 6_800, "Fuel", CASH, null),
                        once(5, 14, "Blood tests - Chughtai Lab", 4_300, "Healthcare", DEBIT_CARD, null)
                ),
                List.of(
                        new Income(0, 12, "Freelance - landing page", 18_000),
                        new Income(1, 20, "Quarterly bonus", 15_000),
                        new Income(2, 16, "Fiverr - bug fixes", 12_000),
                        new Income(5, 22, "Gift from Chachu", 10_000)
                ),
                new double[]{1.00, 0.93, 1.05, 0.88, 1.10, 0.96},
                List.of(
                        new Budget("Bills", 68),
                        new Budget("Food", 91),
                        new Budget("Shopping", 118),
                        new Budget("Fuel", 55),
                        new Budget("Entertainment", 62)
                ),
                List.of(
                        new Goal("New phone", 90_000, 82_000, 2),
                        new Goal("Skardu trip with friends", 60_000, 31_000, 6),
                        new Goal("Honda CB 150F", 480_000, 24_000, 18),
                        new Goal("Mechanical keyboard", 18_000, 18_000, 1)
                )
        );
    }

    /**
     * A manager with a family: higher salary, car, school fees and larger bills.
     */
    static DemoPersona familyManager(String email) {
        return new DemoPersona(
                email,
                260_000,
                List.of(
                        fixed(2, "House rent - DHA Phase 5", 65_000, "Bills", BANK_TRANSFER, null),
                        fixed(5, "School fee - Zara", 22_000, "Bills", BANK_TRANSFER, "Monthly fee"),
                        fixed(7, "Nayatel internet and TV", 4_500, "Bills", ONLINE_PAYMENT, null),
                        monthly(9, "Electricity bill - LESCO", 18_500, "Bills", ONLINE_PAYMENT),
                        monthly(12, "Gas bill - SNGPL", 3_200, "Bills", ONLINE_PAYMENT),
                        monthly(3, "Groceries - Al-Fatah", 21_000, "Food", CREDIT_CARD),
                        monthly(11, "Family dinner - Cafe Aylanto", 7_800, "Food", CREDIT_CARD),
                        monthly(16, "Meat and vegetables", 6_200, "Food", CASH),
                        monthly(21, "Sunday brunch - Butler's", 5_400, "Food", CREDIT_CARD),
                        monthly(28, "Bakery - Gourmet", 1_900, "Food", CASH),
                        monthly(30, "Coffee with a client", 1_450, "Food", CREDIT_CARD),
                        monthly(4, "Car petrol - Shell", 9_500, "Fuel", CREDIT_CARD),
                        monthly(14, "Car petrol - Total Parco", 9_200, "Fuel", CREDIT_CARD),
                        monthly(24, "Car petrol - Shell", 9_400, "Fuel", CREDIT_CARD),
                        fixed(1, "Gym membership - Structure", 8_000, "Healthcare", CREDIT_CARD, null),
                        monthly(18, "Kids' medicines - Fazal Din", 2_300, "Healthcare", CASH),
                        monthly(15, "Clothes - Khaadi", 9_500, "Shopping", CREDIT_CARD),
                        fixed(6, "Netflix Premium", 1_100, "Entertainment", CREDIT_CARD, null),
                        monthly(22, "Family cinema - CUE", 4_600, "Entertainment", CREDIT_CARD),
                        monthly(19, "Motorway toll and parking", 1_800, "Travel", CASH)
                ),
                List.of(
                        once(0, 10, "Flights to Karachi", 38_000, "Travel", CREDIT_CARD, "Cousin's wedding"),
                        once(0, 13, "Wedding outfit - J.", 16_500, "Shopping", CREDIT_CARD, null),
                        once(0, 20, "Joyland with the kids", 6_800, "Entertainment", CASH, null),
                        once(0, 26, "Hotel in Karachi", 21_000, "Travel", CREDIT_CARD, "Two nights"),
                        once(0, 27, "Winter blankets - ChenOne", 8_900, "Shopping", CREDIT_CARD, null),
                        once(1, 17, "Car service - Honda Fort", 19_500, "Fuel", CREDIT_CARD, null),
                        once(2, 14, "Family holiday in Swat", 58_000, "Travel", CREDIT_CARD, "Hotel and driver"),
                        once(3, 23, "Microwave oven - Dawlance", 28_500, "Shopping", DEBIT_CARD, null),
                        once(4, 19, "AC servicing", 7_500, "Bills", CASH, null),
                        once(5, 25, "Family check-up - Doctors Hospital", 17_000, "Healthcare", CREDIT_CARD, null)
                ),
                List.of(
                        new Income(0, 14, "Year-end bonus", 90_000),
                        new Income(1, 18, "Consulting - logistics client", 45_000),
                        new Income(3, 12, "Consulting - logistics client", 45_000),
                        new Income(5, 16, "Sold old laptop", 38_000)
                ),
                new double[]{1.00, 0.95, 1.04, 0.91, 1.08, 1.02},
                List.of(
                        new Budget("Food", 72),
                        new Budget("Bills", 88),
                        new Budget("Travel", 124),
                        new Budget("Fuel", 60),
                        new Budget("Healthcare", 48)
                ),
                List.of(
                        new Goal("Family Umrah", 650_000, 612_000, 3),
                        new Goal("Upgrade to Honda City", 2_400_000, 1_150_000, 12),
                        new Goal("House down payment", 6_000_000, 360_000, 36),
                        new Goal("Zara's school admission", 300_000, 300_000, 2)
                )
        );
    }
}
