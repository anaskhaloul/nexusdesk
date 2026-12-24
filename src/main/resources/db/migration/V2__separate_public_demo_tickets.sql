ALTER TABLE tickets
    ADD COLUMN demo_sample BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE tickets
SET demo_sample = TRUE
WHERE ticket_key IN (
    'NEX-2026-0001',
    'NEX-2026-0002',
    'NEX-2026-0003',
    'NEX-2026-0004',
    'NEX-2026-0005',
    'NEX-2026-0006'
);
