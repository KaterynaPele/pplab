ALTER TABLE repair_orders
    ADD COLUMN final_price NUMERIC(19, 2),
    ADD COLUMN completed_at TIMESTAMP,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;