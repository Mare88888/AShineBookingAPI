ALTER TABLE appointments
    ADD CONSTRAINT appointments_no_overlap
    EXCLUDE USING gist (
        tstzrange(starts_at, ends_at, '[)') WITH &&
    )
    WHERE (status <> 'CANCELLED');
