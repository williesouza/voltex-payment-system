-- V1__create_transactions_table.sql

CREATE TABLE payment_transactions (
    id                   VARCHAR(50)     PRIMARY KEY,
    saga_id              VARCHAR(50)     NOT NULL UNIQUE,
    invoice_id           VARCHAR(50)     NOT NULL,
    client_id            VARCHAR(100)    NOT NULL,
    amount               NUMERIC(12,2)   NOT NULL,
    method               VARCHAR(20)     NOT NULL,
    status               VARCHAR(20)     NOT NULL,
    gateway_reference_id VARCHAR(100),
    error_message        VARCHAR(500),
    created_at           TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP
);

CREATE INDEX idx_pt_saga ON payment_transactions(saga_id);
CREATE INDEX idx_pt_invoice ON payment_transactions(invoice_id);
