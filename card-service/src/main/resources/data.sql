-- Seed data for card-service (masked PII only - no raw card numbers or PINs)
INSERT INTO cards (customer_id, card_number, card_type, pin_hash, last_four, status)
VALUES ('b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', '****1234', 'DEBIT', '$2a$10$placeholderhashunusable', '1234', 'ACTIVE')
ON CONFLICT (card_number) DO NOTHING;

INSERT INTO cards (customer_id, card_number, card_type, pin_hash, last_four, status)
VALUES ('b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', '****5678', 'CREDIT', '$2a$10$placeholderhashunusable', '5678', 'LOCKED')
ON CONFLICT (card_number) DO NOTHING;
