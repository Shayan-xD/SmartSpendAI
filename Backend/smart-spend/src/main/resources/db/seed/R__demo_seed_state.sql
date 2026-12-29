/**
 * Remembers up to which day each demo user has demo data, so restarting the
 * app never adds the same records twice. Development only.
 */
CREATE TABLE IF NOT EXISTS demo_seed_state (
    user_id        BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    seeded_through DATE NOT NULL
);
