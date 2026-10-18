CREATE TABLE blocked_slots (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    starts_at  TIMESTAMPTZ  NOT NULL,
    ends_at    TIMESTAMPTZ  NOT NULL,
    reason     VARCHAR(255),
    CONSTRAINT blocked_slots_time_check CHECK (ends_at > starts_at)
);
