ALTER TABLE ImageReaderSettings
    ADD COLUMN default_reader_mode TEXT NOT NULL DEFAULT 'AUTO';

ALTER TABLE ImageReaderSettings
    ADD COLUMN continuous_page_turn_mode TEXT NOT NULL DEFAULT 'SCREEN';
