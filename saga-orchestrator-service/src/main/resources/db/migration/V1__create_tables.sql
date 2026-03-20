-- V1__create_saga_state_tables.sql

CREATE TABLE payment_sagas (
    id              VARCHAR(50)     PRIMARY KEY,
    invoice_id      VARCHAR(50)     NOT NULL,
    client_id       VARCHAR(100)    NOT NULL,
    installation_id VARCHAR(50)     NOT NULL,
    amount          NUMERIC(12,2)   NOT NULL,
    payment_method  VARCHAR(20)     NOT NULL,
    status          VARCHAR(50)     NOT NULL,
    error_message   VARCHAR(500),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE TABLE suspension_sagas (
    id              VARCHAR(50)     PRIMARY KEY,
    installation_id VARCHAR(50)     NOT NULL,
    client_id       VARCHAR(100)    NOT NULL,
    action          VARCHAR(20)     NOT NULL,   -- CUTOFF or RESTORE
    reason          VARCHAR(255),
    status          VARCHAR(50)     NOT NULL,
    error_message   VARCHAR(500),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE INDEX idx_ps_status ON payment_sagas(status);
CREATE INDEX idx_ss_status ON suspension_sagas(status);
