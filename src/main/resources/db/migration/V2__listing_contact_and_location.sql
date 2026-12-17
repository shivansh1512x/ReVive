ALTER TABLE listings
    ADD COLUMN contact_phone VARCHAR(20) NULL,
    ADD COLUMN latitude DECIMAL(10,7) NULL,
    ADD COLUMN longitude DECIMAL(10,7) NULL;
