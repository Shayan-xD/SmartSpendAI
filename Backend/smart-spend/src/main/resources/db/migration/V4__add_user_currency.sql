/**
 * Adds the currency a user wants amounts shown in.
 *
 * It only changes how amounts are displayed. Stored amounts are not converted.
 */
ALTER TABLE users
    ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'PKR';
