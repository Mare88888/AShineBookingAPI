CREATE TABLE appointments (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name               VARCHAR(255) NOT NULL,
    email              VARCHAR(255) NOT NULL,
    phone              VARCHAR(64),
    car_type           VARCHAR(255),
    service_category   VARCHAR(32)  NOT NULL,
    service_code       VARCHAR(64)  NOT NULL REFERENCES services (code),
    location_type      VARCHAR(32)  NOT NULL,
    distance           VARCHAR(16),
    starts_at          TIMESTAMPTZ  NOT NULL,
    ends_at            TIMESTAMPTZ  NOT NULL,
    status             VARCHAR(16)  NOT NULL,
    locale             VARCHAR(8)   NOT NULL,
    message            TEXT,
    CONSTRAINT appointments_status_check CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'DONE')),
    CONSTRAINT appointments_locale_check CHECK (locale IN ('sl', 'en')),
    CONSTRAINT appointments_time_check CHECK (ends_at > starts_at)
);
