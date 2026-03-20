-- V1__create_installation_and_meter_reading_tables.sql

CREATE TABLE installations (
    id              VARCHAR(50)     PRIMARY KEY,
    client_id       VARCHAR(100)    NOT NULL,
    client_name     VARCHAR(255)    NOT NULL,
    client_email    VARCHAR(255)    NOT NULL,
    address         VARCHAR(500)    NOT NULL,
    state           VARCHAR(2)      NOT NULL,
    consumer_class  VARCHAR(20)     NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    billing_day     INTEGER         NOT NULL DEFAULT 10,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE TABLE meter_readings (
    id                      VARCHAR(36)     PRIMARY KEY,
    installation_id         VARCHAR(50)     NOT NULL REFERENCES installations(id),
    period                  VARCHAR(7)      NOT NULL,
    previous_reading_kwh    DOUBLE PRECISION NOT NULL,
    current_reading_kwh     DOUBLE PRECISION NOT NULL,
    consumption_kwh         DOUBLE PRECISION NOT NULL,
    reading_date            TIMESTAMP       NOT NULL,
    status                  VARCHAR(20)     NOT NULL DEFAULT 'REGISTERED',
    event_published         BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_reading_period UNIQUE (installation_id, period)
);

CREATE INDEX idx_readings_installation ON meter_readings(installation_id);
CREATE INDEX idx_readings_period ON meter_readings(period);
