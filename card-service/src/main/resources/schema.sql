CREATE TABLE IF NOT EXISTS cards (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL,
    card_number VARCHAR(50) NOT NULL UNIQUE,
    card_type VARCHAR(20) NOT NULL CHECK (card_type IN ('DEBIT', 'CREDIT')),
    pin_hash VARCHAR(255) NOT NULL,
    last_four VARCHAR(4) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'LOCKED')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
