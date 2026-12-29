/**
 * Adds the expense categories the app needs. Production only.
 *
 * Development uses db/seed/V2__seed_data.sql instead, which adds the same
 * categories plus demo users. Each environment loads just one of the two
 * folders, so the demo users never exist in production.
 */
INSERT INTO categories (name)
VALUES
    ('Food'),
    ('Bills'),
    ('Shopping'),
    ('Fuel'),
    ('Entertainment'),
    ('Healthcare'),
    ('Travel');
