CREATE TABLE jobs (
    id              UUID PRIMARY KEY,
    type            VARCHAR(100) NOT NULL,
    payload         JSONB        NOT NULL,
    status          VARCHAR(20)  NOT NULL,
    attempts        INT          NOT NULL DEFAULT 0,
    max_attempts    INT          NOT NULL DEFAULT 5,
    idempotency_key VARCHAR(255),
    result          JSONB,
    last_error      TEXT,
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,
    started_at      TIMESTAMPTZ,
    completed_at    TIMESTAMPTZ,
    version         BIGINT       NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX uq_jobs_idempotency_key
    ON jobs (idempotency_key) WHERE idempotency_key IS NOT NULL;

CREATE INDEX idx_jobs_status_created ON jobs (status, created_at DESC);