-- Seed data for notification-service (masked PII only - no real account numbers, emails, or phone numbers)
INSERT INTO notifications (id, customer_id, type, message, status)
VALUES ('11111111-1111-1111-1111-111111111111', 'b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', 'TRANSFER_COMPLETED', 'Your transfer to account ****5678 was completed successfully.', 'SENT')
ON CONFLICT (id) DO NOTHING;

INSERT INTO notifications (id, customer_id, type, message, status)
VALUES ('22222222-2222-2222-2222-222222222222', 'b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', 'ACCOUNT_CREATED', 'A new CHECKING account ending in ****1234 was created for you.', 'SENT')
ON CONFLICT (id) DO NOTHING;

INSERT INTO notifications (id, customer_id, type, message, status)
VALUES ('33333333-3333-3333-3333-333333333333', 'b371d3aa-60c3-40df-a6c5-c17a9b85a8e8', 'CARD_LOCKED', 'Your card ending in ****1234 was locked.', 'DELIVERED')
ON CONFLICT (id) DO NOTHING;
