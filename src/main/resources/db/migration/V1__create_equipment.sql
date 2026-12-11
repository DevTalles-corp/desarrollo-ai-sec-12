CREATE TABLE equipment (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    serial VARCHAR(50) NOT NULL UNIQUE,
    daily_rate NUMERIC(19, 2) NOT NULL CHECK (daily_rate > 0),
    status VARCHAR(20) NOT NULL
);
