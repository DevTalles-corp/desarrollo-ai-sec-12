CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE rental (
    id BIGSERIAL PRIMARY KEY,
    equipment_id BIGINT NOT NULL REFERENCES equipment(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    pricing_mode VARCHAR(20) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    CHECK (end_date >= start_date),
    EXCLUDE USING gist (equipment_id WITH =, daterange(start_date, end_date, '[]') WITH &&)
);

CREATE INDEX rental_equipment_dates_idx ON rental (equipment_id, start_date, end_date);
