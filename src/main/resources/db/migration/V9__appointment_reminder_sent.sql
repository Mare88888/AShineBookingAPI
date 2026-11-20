ALTER TABLE appointments
    ADD COLUMN reminder_sent_at TIMESTAMPTZ;

CREATE INDEX appointments_reminder_due_idx
    ON appointments (starts_at)
    WHERE reminder_sent_at IS NULL
      AND status IN ('PENDING', 'CONFIRMED');
