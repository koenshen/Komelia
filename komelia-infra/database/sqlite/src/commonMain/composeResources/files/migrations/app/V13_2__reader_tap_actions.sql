ALTER TABLE ImageReaderSettings
    ADD COLUMN left_tap_action TEXT NOT NULL DEFAULT 'AUTO';

ALTER TABLE ImageReaderSettings
    ADD COLUMN right_tap_action TEXT NOT NULL DEFAULT 'AUTO';
