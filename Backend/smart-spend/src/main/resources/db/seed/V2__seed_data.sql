/**
 * Seeds initial development data for SmartSpend.
 *
 * This data is intended for local development and testing.
 */


/**
 * Seed default expense categories.
 */
INSERT INTO categories (
    name,
    created_at,
    updated_at
)
VALUES
    ('Food', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Bills', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Shopping', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Fuel', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Entertainment', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Healthcare', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Travel', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


/**
 * Seed development users.
 *
 * <p>The passwords are BCrypt encoded and both users
 * can log in using the development password {@code password123}.</p>
 */
INSERT INTO users (
    name,
    email,
    password,
    created_at,
    updated_at
)
VALUES
    (
        'Shayan Chughtai',
        'shayan@example.com',
        '$2a$12$2ne44MG6KYjzblF8uIAZqufnOJc/gRU4nQipqL96Qs1JLzM5XohbO',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Ali Khan',
        'ali@example.com',
        '$2a$12$qeNNmwJ8.C11YDHw2G6UeO2myAlFjCvKeucGAkMQQmqCZQkDioLeC',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed income records for Shayan.
 */
INSERT INTO incomes (
    source,
    amount,
    income_date,
    user_id,
    created_at,
    updated_at
)
VALUES
    (
        'Salary',
        150000.00,
        '2026-08-01',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Freelancing',
        25000.00,
        '2026-08-05',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed income records for Ali.
 */
INSERT INTO incomes (
    source,
    amount,
    income_date,
    user_id,
    created_at,
    updated_at
)
VALUES
    (
        'Salary',
        120000.00,
        '2026-08-01',
        2,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed expenses for Shayan.
 *
 * Category IDs:
 * 1 = Food
 * 2 = Bills
 * 3 = Shopping
 * 4 = Fuel
 * 5 = Entertainment
 * 6 = Healthcare
 * 7 = Travel
 */
INSERT INTO expenses (
    title,
    amount,
    expense_date,
    payment_method,
    notes,
    user_id,
    category_id,
    created_at,
    updated_at
)
VALUES
    (
        'Pizza',
        1200.00,
        '2026-08-03',
        'CASH',
        'Dinner',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Electricity Bill',
        8500.00,
        '2026-08-04',
        'BANK_TRANSFER',
        'Monthly electricity bill',
        1,
        2,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Fuel',
        5000.00,
        '2026-08-06',
        'DEBIT_CARD',
        'Car fuel',
        1,
        4,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'T-Shirt',
        3500.00,
        '2026-08-07',
        'CREDIT_CARD',
        'Clothing',
        1,
        3,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed expenses for Ali.
 */
INSERT INTO expenses (
    title,
    amount,
    expense_date,
    payment_method,
    notes,
    user_id,
    category_id,
    created_at,
    updated_at
)
VALUES
    (
        'Groceries',
        7000.00,
        '2026-08-03',
        'DEBIT_CARD',
        'Monthly groceries',
        2,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Fuel',
        4000.00,
        '2026-08-05',
        'CASH',
        'Bike fuel',
        2,
        4,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed monthly budgets for Shayan.
 */
INSERT INTO budgets (
    monthly_limit,
    month,
    year,
    user_id,
    category_id,
    created_at,
    updated_at
)
VALUES
    (
        20000.00,
        8,
        2026,
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        10000.00,
        8,
        2026,
        1,
        2,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        15000.00,
        8,
        2026,
        1,
        3,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        10000.00,
        8,
        2026,
        1,
        4,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed monthly budgets for Ali.
 */
INSERT INTO budgets (
    monthly_limit,
    month,
    year,
    user_id,
    category_id,
    created_at,
    updated_at
)
VALUES
    (
        15000.00,
        8,
        2026,
        2,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        8000.00,
        8,
        2026,
        2,
        4,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed saving goals for Shayan.
 */
INSERT INTO saving_goals (
    title,
    target_amount,
    current_amount,
    deadline,
    user_id,
    created_at,
    updated_at
)
VALUES
    (
        'New Laptop',
        250000.00,
        75000.00,
        '2027-01-01',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        'Emergency Fund',
        500000.00,
        120000.00,
        '2027-06-01',
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );


/**
 * Seed saving goals for Ali.
 */
INSERT INTO saving_goals (
    title,
    target_amount,
    current_amount,
    deadline,
    user_id,
    created_at,
    updated_at
)
VALUES
    (
        'New Phone',
        150000.00,
        40000.00,
        '2027-02-01',
        2,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );