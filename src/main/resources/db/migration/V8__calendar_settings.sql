CREATE TABLE calendar_settings (
    id              INTEGER PRIMARY KEY,
    buffer_minutes  INTEGER NOT NULL CHECK (buffer_minutes >= 0),
    CONSTRAINT calendar_settings_singleton CHECK (id = 1)
);

INSERT INTO calendar_settings (id, buffer_minutes) VALUES (1, 15);
