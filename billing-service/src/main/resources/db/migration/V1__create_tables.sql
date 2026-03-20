-- V1__create_billing_tables.sql

CREATE TABLE tariff_bands (
    id                VARCHAR(36)     PRIMARY KEY,
    band              VARCHAR(10)     NOT NULL,
    surcharge_per_kwh NUMERIC(10,6)   NOT NULL,
    active            BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE tariff_rates (
    id              VARCHAR(36)     PRIMARY KEY,
    consumer_class  VARCHAR(20)     NOT NULL,
    state           VARCHAR(2)      NOT NULL,
    base_rate       NUMERIC(10,6) NOT NULL,
    icms_rate       NUMERIC(6,4)  NOT NULL,
    pis_rate        NUMERIC(6,4)  NOT NULL,
    cofins_rate     NUMERIC(6,4)  NOT NULL,
    cip_amount      NUMERIC(10,2) NOT NULL,
    active          BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_tariff_rate UNIQUE (consumer_class, state, active)
);

CREATE TABLE billing_records (
    id              VARCHAR(36)      PRIMARY KEY,
    installation_id VARCHAR(50)      NOT NULL,
    client_id       VARCHAR(100)     NOT NULL,
    period          VARCHAR(7)       NOT NULL,
    consumption_kwh DOUBLE PRECISION NOT NULL,
    base_rate       NUMERIC(10,6) NOT NULL,
    band_surcharge  NUMERIC(10,6) NOT NULL,
    tariff_band     VARCHAR(10)  NOT NULL,
    base_amount     NUMERIC(12,2) NOT NULL,
    icms            NUMERIC(10,2) NOT NULL,
    pis             NUMERIC(10,2) NOT NULL,
    cofins          NUMERIC(10,2) NOT NULL,
    cip             NUMERIC(10,2) NOT NULL,
    tax_amount      NUMERIC(12,2) NOT NULL,
    total_amount    NUMERIC(12,2) NOT NULL,
    due_date        TIMESTAMP    NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'COMPUTED',
    event_published BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_billing_record UNIQUE (installation_id, period)
);

CREATE INDEX idx_billing_installation ON billing_records(installation_id);
