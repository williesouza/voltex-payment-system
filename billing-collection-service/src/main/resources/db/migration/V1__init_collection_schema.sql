CREATE TABLE collection_rules (
    id SERIAL PRIMARY KEY,
    days_offset INT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE collection_events (
    id VARCHAR(50) PRIMARY KEY,
    invoice_id VARCHAR(50) NOT NULL,
    rule_id INT NOT NULL REFERENCES collection_rules(id),
    executed_at TIMESTAMP NOT NULL
);

-- Seed basic collection rules based on the implementation plan
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (-5, 'COLLECTION_D_MINUS_5', 'Lembrete de vencimento próximo');
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (0, 'COLLECTION_D0', 'Fatura vencida hoje');
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (3, 'COLLECTION_D3', 'Aviso de atraso com multa e juros');
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (7, 'COLLECTION_D7', '2a notificação - risco de suspensão');
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (15, 'COLLECTION_D15', 'Aviso formal de corte (prazo legal)');
INSERT INTO collection_rules (days_offset, action_type, description) VALUES (30, 'COLLECTION_D30_SUSPENSION', 'Saga de suspensão do fornecimento');
