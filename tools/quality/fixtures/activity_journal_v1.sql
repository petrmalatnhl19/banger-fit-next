-- Executable reference schema for synthetic acceptance tests only.
-- The final Room-generated schema must separately pass equivalent behavioral tests.
CREATE TABLE activity_journal (
    entry_id TEXT NOT NULL PRIMARY KEY
        CHECK (length(entry_id) = 36 AND entry_id = lower(entry_id)),
    kind TEXT NOT NULL CHECK (kind IN ('WALK', 'RUN', 'EXERCISE', 'OTHER')),
    day_epoch INTEGER NOT NULL CHECK (typeof(day_epoch) = 'integer')
);
CREATE INDEX activity_journal_day_id ON activity_journal(day_epoch DESC, entry_id ASC);
