/**
 * Adds action metadata to AI messages.
 *
 * Stores a compact JSON description of the backend action
 * behind an ASSISTANT message (action, status, and the
 * identifying fields of the affected record) so follow-up
 * requests such as "change that to 600" can be resolved.
 *
 * Nullable: USER messages and messages created before this
 * migration have no metadata.
 *
 * Note: V2 lives in db/seed; Flyway versions are shared
 * across both locations, so this is V3.
 */
ALTER TABLE ai_messages
    ADD COLUMN action_metadata TEXT;
