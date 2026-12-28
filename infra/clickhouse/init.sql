CREATE TABLE IF NOT EXISTS note_events
(
    event_id UUID,
    type LowCardinality(String),
    note_id UInt64,
    author String,
    occurred_at DateTime64(3, 'UTC'),
    trace_id String
)
ENGINE = MergeTree
PARTITION BY toYYYYMM(occurred_at)
ORDER BY (author, occurred_at, note_id, event_id);