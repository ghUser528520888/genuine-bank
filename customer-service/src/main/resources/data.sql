-- Seed data for customer-service (masked PII only)
INSERT INTO customers (username, full_name, ssn, email, phone, street, city, state, zip, date_of_birth)
VALUES ('customer_1001', 'John Doe', '123-45-6789', 'john@example.com', '555-123-4567', '123 Main St', 'Springfield', 'IL', '62701', '1990-01-15')
ON CONFLICT (username) DO NOTHING;