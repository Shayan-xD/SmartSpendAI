/**
 * Creates the users table.
 *
 * Stores authentication and basic profile information
 * for each SmartSpend user.
 */
CREATE TABLE users (
    /**
     * Unique identifier for the user.
     */
                       id BIGSERIAL PRIMARY KEY,

    /**
     * User's display name.
     */
                       name VARCHAR(100) NOT NULL,

    /**
     * User's unique email address.
     */
                       email VARCHAR(255) NOT NULL UNIQUE,

    /**
     * Encrypted user password.
     */
                       password VARCHAR(255) NOT NULL,

    /**
     * Timestamp when the record was created.
     */
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                       created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                       updated_by BIGINT
);


/**
 * Creates the categories table.
 *
 * Stores predefined expense categories used to classify
 * expenses and budgets.
 */
CREATE TABLE categories (
    /**
     * Unique identifier for the category.
     */
                            id BIGSERIAL PRIMARY KEY,

    /**
     * Name of the expense category.
     *
     * Example: Food, Fuel, Shopping.
     */
                            name VARCHAR(100) NOT NULL UNIQUE,

    /**
     * Timestamp when the record was created.
     */
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                            created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                            updated_by BIGINT
);


/**
 * Creates the expenses table.
 *
 * Stores individual expense transactions made by users.
 */
CREATE TABLE expenses (
    /**
     * Unique identifier for the expense.
     */
                          id BIGSERIAL PRIMARY KEY,

    /**
     * Short description of the expense.
     */
                          title VARCHAR(255) NOT NULL,

    /**
     * Amount spent.
     */
                          amount NUMERIC(12, 2) NOT NULL,

    /**
     * Date on which the expense occurred.
     */
                          expense_date DATE NOT NULL,

    /**
     * Payment method used for the expense.
     */
                          payment_method VARCHAR(50) NOT NULL,

    /**
     * Optional notes associated with the expense.
     */
                          notes TEXT,

    /**
     * Identifier of the user who made the expense.
     */
                          user_id BIGINT NOT NULL,

    /**
     * Identifier of the category associated with the expense.
     */
                          category_id BIGINT NOT NULL,

    /**
     * Timestamp when the record was created.
     */
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                          created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                          updated_by BIGINT,

    /**
     * Ensures every expense belongs to an existing user.
     */
                          CONSTRAINT fk_expense_user
                              FOREIGN KEY (user_id)
                                  REFERENCES users(id),

    /**
     * Ensures every expense belongs to an existing category.
     */
                          CONSTRAINT fk_expense_category
                              FOREIGN KEY (category_id)
                                  REFERENCES categories(id)
);


/**
 * Creates the incomes table.
 *
 * Stores individual income transactions received by users.
 */
CREATE TABLE incomes (
    /**
     * Unique identifier for the income record.
     */
                         id BIGSERIAL PRIMARY KEY,

    /**
     * Source of the income.
     */
                         source VARCHAR(255) NOT NULL,

    /**
     * Amount received.
     */
                         amount NUMERIC(12, 2) NOT NULL,

    /**
     * Date on which the income was received.
     */
                         income_date DATE NOT NULL,

    /**
     * Identifier of the user who received the income.
     */
                         user_id BIGINT NOT NULL,

    /**
     * Timestamp when the record was created.
     */
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                         created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                         updated_by BIGINT,

    /**
     * Ensures every income belongs to an existing user.
     */
                         CONSTRAINT fk_income_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id)
);


/**
 * Creates the budgets table.
 *
 * Stores monthly spending limits set by users
 * for individual expense categories.
 */
CREATE TABLE budgets (
    /**
     * Unique identifier for the budget.
     */
                         id BIGSERIAL PRIMARY KEY,

    /**
     * Maximum amount the user intends to spend
     * for the category during the specified month.
     */
                         monthly_limit NUMERIC(12, 2) NOT NULL,

    /**
     * Month for which the budget applies.
     */
                         month INTEGER NOT NULL,

    /**
     * Year for which the budget applies.
     */
                         year INTEGER NOT NULL,

    /**
     * Identifier of the user who created the budget.
     */
                         user_id BIGINT NOT NULL,

    /**
     * Identifier of the category for which
     * the budget was created.
     */
                         category_id BIGINT NOT NULL,

    /**
     * Timestamp when the record was created.
     */
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                         created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                         updated_by BIGINT,

    /**
     * Ensures every budget belongs to an existing user.
     */
                         CONSTRAINT fk_budget_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id),

    /**
     * Ensures every budget belongs to an existing category.
     */
                         CONSTRAINT fk_budget_category
                             FOREIGN KEY (category_id)
                                 REFERENCES categories(id),

    /**
     * Prevents multiple budgets for the same user,
     * category, month, and year.
     */
                         CONSTRAINT uq_user_category_month_year
                             UNIQUE (user_id, category_id, month, year)
);


/**
 * Creates the saving_goals table.
 *
 * Stores financial goals that users want to achieve.
 */
CREATE TABLE saving_goals (
    /**
     * Unique identifier for the saving goal.
     */
                              id BIGSERIAL PRIMARY KEY,

    /**
     * Name or description of the saving goal.
     */
                              title VARCHAR(255) NOT NULL,

    /**
     * Total amount the user wants to save.
     */
                              target_amount NUMERIC(12, 2) NOT NULL,

    /**
     * Amount currently saved toward the goal.
     */
                              current_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,

    /**
     * Optional deadline for achieving the goal.
     */
                              deadline DATE,

    /**
     * Identifier of the user who owns the saving goal.
     */
                              user_id BIGINT NOT NULL,

    /**
     * Timestamp when the record was created.
     */
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the record was last updated.
     */
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Identifier of the user who created this record.
     */
                              created_by BIGINT,

    /**
     * Identifier of the user who last updated this record.
     */
                              updated_by BIGINT,

    /**
     * Ensures every saving goal belongs to an existing user.
     */
                              CONSTRAINT fk_saving_goal_user
                                  FOREIGN KEY (user_id)
                                      REFERENCES users(id)
);
/**
 * Creates the ai_conversations table.
 *
 * Stores a conversation between a user and the
 * SmartSpend AI assistant.
 *
 * Each user has one active conversation.
 */
CREATE TABLE ai_conversations (
    /**
     * Unique identifier for the conversation.
     */
                                  id BIGSERIAL PRIMARY KEY,

    /**
     * Identifier of the user who owns the conversation.
     */
                                  user_id BIGINT NOT NULL,

    /**
     * Timestamp when the conversation was created.
     */
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Timestamp when the conversation was last updated.
     */
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Ensures every conversation belongs to an existing user.
     */
                                  CONSTRAINT fk_ai_conversation_user
                                      FOREIGN KEY (user_id)
                                          REFERENCES users(id)
                                          ON DELETE CASCADE,

    /**
     * Ensures a user has only one conversation.
     */
                                  CONSTRAINT uq_ai_conversation_user
                                      UNIQUE (user_id)
);


/**
 * Creates the ai_messages table.
 *
 * Stores individual messages exchanged between the
 * user and SmartSpend AI.
 */
CREATE TABLE ai_messages (
    /**
     * Unique identifier for the message.
     */
                             id BIGSERIAL PRIMARY KEY,

    /**
     * Identifier of the conversation this message belongs to.
     */
                             conversation_id BIGINT NOT NULL,

    /**
     * Role of the message sender.
     *
     * Valid values:
     * USER
     * ASSISTANT
     */
                             role VARCHAR(20) NOT NULL,

    /**
     * Actual message content.
     */
                             content TEXT NOT NULL,

    /**
     * Position of the message within the conversation.
     *
     * Used to preserve the exact order of conversation.
     */
                             sequence_number BIGINT NOT NULL,

    /**
     * Timestamp when the message was created.
     */
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    /**
     * Ensures every message belongs to an existing conversation.
     */
                             CONSTRAINT fk_ai_message_conversation
                                 FOREIGN KEY (conversation_id)
                                     REFERENCES ai_conversations(id)
                                     ON DELETE CASCADE,

    /**
     * Only USER and ASSISTANT messages are allowed.
     */
                             CONSTRAINT chk_ai_message_role
                                 CHECK (role IN ('USER', 'ASSISTANT')),

    /**
     * Prevents two messages in the same conversation
     * from having the same sequence number.
     */
                             CONSTRAINT uq_ai_message_sequence
                                 UNIQUE (conversation_id, sequence_number)
);


/**
 * Index used when retrieving messages belonging
 * to a conversation.
 */
CREATE INDEX idx_ai_message_conversation
    ON ai_messages(conversation_id);


/**
 * Index used when retrieving messages in
 * chronological conversation order.
 */
CREATE INDEX idx_ai_message_conversation_sequence
    ON ai_messages(conversation_id, sequence_number);