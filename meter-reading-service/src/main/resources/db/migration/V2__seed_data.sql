-- V2__seed_data.sql — sample installations for testing

INSERT INTO installations (id, client_id, client_name, client_email, address, state, consumer_class, status, billing_day)
VALUES
  ('UC-001', 'C001', 'João Silva', 'joao.silva@email.com', 'Rua das Flores, 123 - São Paulo, SP', 'SP', 'RESIDENTIAL', 'ACTIVE', 10),
  ('UC-002', 'C002', 'Empresa XYZ Ltda', 'faturamento@xyz.com.br', 'Av. Industrial, 500 - Guarulhos, SP', 'SP', 'COMMERCIAL', 'ACTIVE', 15),
  ('UC-003', 'C003', 'Maria Santos', 'maria.santos@email.com', 'Rua Boa Vista, 45 - Campinas, SP', 'SP', 'RESIDENTIAL', 'ACTIVE', 7),
  ('UC-004', 'C004', 'Fábrica ABC S.A.', 'energia@fabricaabc.com.br', 'Rod. Anhanguera, Km 60 - Jundiaí, SP', 'SP', 'INDUSTRIAL', 'ACTIVE', 20);
