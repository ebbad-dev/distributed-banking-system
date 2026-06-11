PRAGMA foreign_keys = ON;

-- ==========================================================
-- 1. Banks
-- ==========================================================
INSERT INTO banks (id, created_at, updated_at, bank_identifier, name) 
VALUES ('B001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '091000019', 'My Test Bank');

-- ==========================================================
-- 2. Customers
-- ==========================================================
INSERT INTO customers (id, created_at, updated_at, full_name, password_hash) 
VALUES 
('CUST-A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'Alice Smith', 'hash_alice_123'),
('CUST-B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'Bob Jones', 'hash_bob_456');

-- ==========================================================
-- 3. System Config
-- ==========================================================
INSERT INTO system_config (id, created_at, updated_at, maintenance_mode, simulate_network_error)
VALUES 
('conf-001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);

-- ==========================================================
-- 4. Branches
-- ==========================================================
INSERT INTO branches (id, created_at, updated_at, branch_identifier, bank_id) 
VALUES 
('BR001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'NY-001', 'B001'),
('BR-002', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'NY-002', 'BANK-001');

-- ==========================================================
-- 5. Accounts
-- ==========================================================
INSERT INTO accounts (id, created_at, updated_at, state, balance_amount, balance_currency, account_type, customer_id, branch_id, interest_rate, overdraft_limit_amount, overdraft_limit_currency) 
VALUES 
('ACC-A', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ACTIVE', 0.00, 'USD', 'SAVINGS', 'CUST-A', 'BR-001', 0.025, NULL, NULL),
('ACC-B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ACTIVE', 0.00, 'USD', 'SAVINGS', 'CUST-B', 'BR-002', 0.025, NULL, NULL);

-- ==========================================================
-- 6. Transactions
-- ==========================================================
INSERT INTO transactions (id, created_at, updated_at, amount_val, amount_currency, state, transaction_category, source_account_id, destination_account_id, source_debited, destination_credited)
VALUES 
('TX-100', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 200.00, 'USD', 'COMPLETED', 'INTRA', 'ACC-A', 'ACC-B', 1, 1);

-- ==========================================================
-- 7. Ledger Entries
-- ==========================================================
INSERT INTO ledger_entries (id, created_at, updated_at, entry_identifier, amount_val, amount_currency, transaction_ref_id)
VALUES 
('LED-100', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ENTRY-TX-100', 200.00, 'USD', 'TX-100');

-- ==========================================================
-- 8. Audit Logs
-- ==========================================================
INSERT INTO audit_logs (id, created_at, updated_at, message, log_type, transaction_id, user_id, event_type, failure_type)
VALUES 
('LOG-001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'Transfer of 200.00 USD successful', 'TRANSACTION', 'TX-100', NULL, NULL, NULL);
