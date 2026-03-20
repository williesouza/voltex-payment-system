-- V1__create_invoice_tables.sql

CREATE TABLE invoices (
    id              VARCHAR(36)     PRIMARY KEY,
    installation_id VARCHAR(50)     NOT NULL,
    client_id       VARCHAR(100)    NOT NULL,
    client_email    VARCHAR(255)    NOT NULL,
    client_name     VARCHAR(255)    NOT NULL,
    period          VARCHAR(7)      NOT NULL,
    consumption_kwh DOUBLE PRECISION NOT NULL,
    base_amount     NUMERIC(12,2)   NOT NULL,
    tax_amount      NUMERIC(12,2)   NOT NULL,
    total_amount    NUMERIC(12,2)   NOT NULL,
    tariff_band     VARCHAR(10)     NOT NULL,
    barcode_number  VARCHAR(100)    UNIQUE,
    due_date        TIMESTAMP       NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'OPEN',
    current_saga_id VARCHAR(50),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP,
    paid_at         TIMESTAMP,
    CONSTRAINT uq_invoice_period UNIQUE (installation_id, period)
);

CREATE TABLE invoice_items (
    id              VARCHAR(36)     PRIMARY KEY,
    invoice_id      VARCHAR(36)     NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    description     VARCHAR(255)    NOT NULL,
    quantity        NUMERIC(12,4)   NOT NULL,
    unit            VARCHAR(10),
    unit_price      NUMERIC(12,6)   NOT NULL,
    total           NUMERIC(12,2)   NOT NULL
);

CREATE INDEX idx_invoices_client ON invoices(client_id);
CREATE INDEX idx_invoices_due_date ON invoices(due_date);
CREATE INDEX idx_invoices_status ON invoices(status);
