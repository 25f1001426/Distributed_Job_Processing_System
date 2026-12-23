CREATE TABLE outbox_events (
    id           BIGSERIAL PRIMARY KEY,
    job_id       UUID         NOT NULL REFERENCES jobs (id),
    routing_key  VARCHAR(100) NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    published_at TIMESTAMPTZ
);
CREATE INDEX idx_outbox_unpublished ON outbox_events (id) WHERE published_at IS NULL;