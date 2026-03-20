CREATE TABLE supply_status (
    installation_id VARCHAR(50) PRIMARY KEY,
    status VARCHAR(50) NOT NULL,
    last_updated_at TIMESTAMP NOT NULL,
    reason VARCHAR(255)
);

CREATE TABLE suspension_history (
    id VARCHAR(50) PRIMARY KEY,
    installation_id VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL, -- SUSPENDED, RESTORED
    saga_id VARCHAR(50),
    executed_at TIMESTAMP NOT NULL,
    reason VARCHAR(255)
);
