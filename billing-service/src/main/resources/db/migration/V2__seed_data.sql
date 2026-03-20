-- V2__seed_billing_data.sql — tariff bands and rates for SP state

-- Tariff Band: RED2 (bandeira vermelha patamar 2 — active for demo)
INSERT INTO tariff_bands (id, band, surcharge_per_kwh, active) VALUES
  ('b1f8e124-2c70-4b9e-9d1a-1a2b3c4d5e6f', 'GREEN',  0.000000, FALSE),
  ('c2f9e235-3d81-5c0f-0e2b-2b3c4d5e6f7a', 'YELLOW', 0.013430, FALSE),
  ('d3f0f346-4e92-6d1a-1f3c-3c4d5e6f7a8b', 'RED1',   0.044630, FALSE),
  ('e4f1a457-5f03-7e2b-2a4d-4d5e6f7a8b9c', 'RED2',   0.078770, TRUE);

-- Tariff Rates — São Paulo (SP)
INSERT INTO tariff_rates (id, consumer_class, state, base_rate, icms_rate, pis_rate, cofins_rate, cip_amount, active) VALUES
  ('f5f2b568-6a14-8f3c-3b5e-5e6f7a8b9c0d', 'RESIDENTIAL', 'SP', 0.693100, 0.1200, 0.065, 0.030, 7.50, TRUE),
  ('a6f3c679-7b25-9a4d-4c6f-6f7a8b9c0d1e', 'COMMERCIAL',  'SP', 0.758400, 0.1200, 0.065, 0.030, 15.00, TRUE),
  ('b7f4d78a-8c36-0b5e-5d7g-7g8a9b0c1d2e', 'INDUSTRIAL',  'SP', 0.412300, 0.1200, 0.065, 0.030, 50.00, TRUE);

-- Tariff Rates — Rio de Janeiro (RJ)
INSERT INTO tariff_rates (id, consumer_class, state, base_rate, icms_rate, pis_rate, cofins_rate, cip_amount, active) VALUES
  ('c8f5e89b-9d47-1c6f-6e8h-8h9b0c1d2e3f', 'RESIDENTIAL', 'RJ', 0.754000, 0.1800, 0.065, 0.030, 8.00, TRUE),
  ('d9f6f90c-0e58-2d7g-7f9i-9i0c1d2e3f4g', 'COMMERCIAL',  'RJ', 0.812000, 0.1800, 0.065, 0.030, 18.00, TRUE),
  ('e0f7a01d-1f69-3e8h-8g0j-0j1d2e3f4g5h', 'INDUSTRIAL',  'RJ', 0.445000, 0.1800, 0.065, 0.030, 55.00, TRUE);
