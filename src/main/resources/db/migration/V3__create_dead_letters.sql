CREATE TABLE dead_letters (
    id          BIGSERIAL PRIMARY KEY,
    job_id      UUID,                     
    source      VARCHAR(20)  NOT NULL,  
    reason      TEXT,
    body        TEXT,
    attempts    INT,
    message_id  VARCHAR(255),
    created_at  TIMESTAMPTZ  NOT NULL,
    replayed_at TIMESTAMPTZ
);
CREATE UNIQUE INDEX uq_dead_letters_message_id
    ON dead_letters (message_id) WHERE message_id IS NOT NULL;

CREATE INDEX idx_dead_letters_job ON dead_letters (job_id);
CREATE INDEX idx_dead_letters_created ON dead_letters (created_at DESC);