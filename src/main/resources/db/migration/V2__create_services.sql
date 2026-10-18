CREATE TABLE services (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code              VARCHAR(64)  NOT NULL UNIQUE,
    name_sl           VARCHAR(255) NOT NULL,
    name_en           VARCHAR(255) NOT NULL,
    duration_minutes  INTEGER      NOT NULL CHECK (duration_minutes > 0),
    active            BOOLEAN      NOT NULL DEFAULT TRUE
);
