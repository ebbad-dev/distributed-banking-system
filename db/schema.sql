--Schema of Distributed Banking System Database

PRAGMA foreign_keys = ON;

-- ==========================================================
-- 1. INDEPENDENT TABLES
-- ==========================================================

CREATE TABLE IF NOT EXISTS banks (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    bank_identifier TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS customers (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    full_name TEXT NOT NULL,
    password_hash TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS system_config (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    maintenance_mode BOOLEAN DEFAULT 0,
    simulate_network_error BOOLEAN DEFAULT 0
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    message TEXT NOT NULL,
    log_type TEXT NOT NULL,
    transaction_id TEXT,
    user_id TEXT,
    event_type TEXT,
    failure_type TEXT
);

-- ==========================================================
-- 2. DEPENDENT LEVEL 1 (Depends on Banks)
-- ==========================================================

CREATE TABLE IF NOT EXISTS branches (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    branch_identifier TEXT NOT NULL UNIQUE,
    bank_id TEXT,
    FOREIGN KEY (bank_id) REFERENCES banks(id)
);

-- ==========================================================
-- 3. DEPENDENT LEVEL 2 (Depends on Branches, Customers)
-- ==========================================================

CREATE TABLE IF NOT EXISTS accounts (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    state TEXT NOT NULL,
    balance_amount DECIMAL(15,2) NOT NULL,
    balance_currency TEXT NOT NULL,
    account_type TEXT NOT NULL,
    customer_id TEXT NOT NULL,
    branch_id TEXT,
    interest_rate DECIMAL(5,4),
    overdraft_limit_amount DECIMAL(15,2),
    overdraft_limit_currency TEXT,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT chk_account_type_integrity CHECK (
        (account_type = 'SAVINGS' AND overdraft_limit_amount IS NULL AND overdraft_limit_currency IS NULL)
        OR 
        (account_type = 'CURRENT' AND interest_rate IS NULL)
    )
);

-- ==========================================================
-- 4. DEPENDENT LEVEL 3 (Depends on Accounts)
-- ==========================================================

CREATE TABLE IF NOT EXISTS transactions (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    amount_val DECIMAL(15,2) NOT NULL,
    amount_currency TEXT NOT NULL,
    state TEXT NOT NULL,
    transaction_category TEXT NOT NULL,
    source_account_id TEXT NOT NULL,
    destination_account_id TEXT NOT NULL,
    source_debited BOOLEAN DEFAULT 0,
    destination_credited BOOLEAN DEFAULT 0,
    remote_sent BOOLEAN DEFAULT 0,
    remote_confirmed BOOLEAN DEFAULT 0,
    destination_bank_id TEXT,
    FOREIGN KEY (source_account_id) REFERENCES accounts(id),
    FOREIGN KEY (destination_account_id) REFERENCES accounts(id)
);

-- ==========================================================
-- 5. DEPENDENT LEVEL 4 (Depends on Transactions)
-- ==========================================================

CREATE TABLE IF NOT EXISTS ledger_entries (
    id TEXT PRIMARY KEY,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    entry_identifier TEXT NOT NULL UNIQUE,
    amount_val DECIMAL(15,2) NOT NULL,
    amount_currency TEXT NOT NULL,
    transaction_ref_id TEXT,
    FOREIGN KEY (transaction_ref_id) REFERENCES transactions(id)
);

-- ==========================================================
-- 6. INDEXES
-- ==========================================================

CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts(customer_id);
CREATE INDEX IF NOT EXISTS idx_audit_created ON audit_logs(created_at);
