-- Seed data for account-service (masked account numbers only)
INSERT INTO accounts (customer_id, account_number, account_type, balance, version)
VALUES ('b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', '1234567890123456', 'CHECKING', 1500.00, 0)
ON CONFLICT (account_number) DO NOTHING;

INSERT INTO accounts (customer_id, account_number, account_type, balance, version)
VALUES ('b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', '9876543210987654', 'SAVINGS', 5000.00, 0)
ON CONFLICT (account_number) DO NOTHING;