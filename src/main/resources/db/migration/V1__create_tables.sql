-- =========================================================
-- V1__init_banking_schema.sql
-- Banking Microservices Initial Schema
-- =========================================================

CREATE TABLE banking.app_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(150) UNIQUE,
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE banking.customers (
    id BIGSERIAL PRIMARY KEY,
    customer_code VARCHAR(50) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150),
    phone VARCHAR(30),
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    province VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_customers_created_by
        FOREIGN KEY (created_by) REFERENCES banking.app_users(id)
);

CREATE TABLE banking.accounts (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    account_type VARCHAR(30) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CAD',
    balance NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id) REFERENCES banking.customers(id),
    CONSTRAINT fk_accounts_created_by
        FOREIGN KEY (created_by) REFERENCES banking.app_users(id)
);

CREATE TABLE banking.beneficiaries (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    beneficiary_name VARCHAR(150) NOT NULL,
    bank_name VARCHAR(150),
    beneficiary_account_number VARCHAR(50) NOT NULL,
    beneficiary_ifsc_swift VARCHAR(50),
    nickname VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_beneficiaries_customer
        FOREIGN KEY (customer_id) REFERENCES banking.customers(id)
);

CREATE TABLE banking.transfers (
    id BIGSERIAL PRIMARY KEY,
    transfer_ref VARCHAR(100) NOT NULL UNIQUE,
    from_account_id BIGINT NOT NULL,
    to_account_id BIGINT NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CAD',
    status VARCHAR(30) NOT NULL,
    remarks VARCHAR(255),
    initiated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT fk_transfers_from_account
        FOREIGN KEY (from_account_id) REFERENCES banking.accounts(id),
    CONSTRAINT fk_transfers_to_account
        FOREIGN KEY (to_account_id) REFERENCES banking.accounts(id),
    CONSTRAINT fk_transfers_initiated_by
        FOREIGN KEY (initiated_by) REFERENCES banking.app_users(id),
    CONSTRAINT chk_transfers_amount
        CHECK (amount > 0)
);

CREATE TABLE banking.transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_ref VARCHAR(100) NOT NULL UNIQUE,
    account_id BIGINT NOT NULL,
    transfer_id BIGINT,
    transaction_type VARCHAR(30) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    balance_after NUMERIC(19,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CAD',
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES banking.accounts(id),
    CONSTRAINT fk_transactions_transfer
        FOREIGN KEY (transfer_id) REFERENCES banking.transfers(id),
    CONSTRAINT chk_transactions_amount
        CHECK (amount > 0)
);

CREATE TABLE banking.outbox_events (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL UNIQUE,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    retry_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP
);

CREATE TABLE banking.processed_events (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL UNIQUE,
    consumer_group VARCHAR(100),
    processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE banking.audit_log (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    performed_by BIGINT,
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_log_performed_by
        FOREIGN KEY (performed_by) REFERENCES banking.app_users(id)
);

-- =========================================================
-- Indexes
-- =========================================================

CREATE INDEX idx_accounts_customer_id ON banking.accounts(customer_id);
CREATE INDEX idx_beneficiaries_customer_id ON banking.beneficiaries(customer_id);

CREATE INDEX idx_transfers_from_account_id ON banking.transfers(from_account_id);
CREATE INDEX idx_transfers_to_account_id ON banking.transfers(to_account_id);
CREATE INDEX idx_transfers_status ON transfers(status);

CREATE INDEX idx_transactions_account_id ON banking.transactions(account_id);
CREATE INDEX idx_transactions_transfer_id ON banking.transactions(transfer_id);
CREATE INDEX idx_transactions_type ON banking.transactions(transaction_type);
CREATE INDEX idx_transactions_created_at ON banking.transactions(created_at);

CREATE INDEX idx_outbox_status ON banking.outbox_events(status);
CREATE INDEX idx_outbox_created_at ON banking.outbox_events(created_at);

CREATE INDEX idx_processed_events_event_id ON banking.processed_events(event_id);

CREATE INDEX idx_audit_entity ON banking.audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_performed_at ON banking.audit_log(performed_at);