-- Accurate Banking System - PostgreSQL Database Schema
-- Author: Kevi Nshuti (Requirements Lead)
-- Description: Complete database schema with tables, relationships, and constraints

-- Drop existing tables if they exist (for development)
DROP TABLE IF EXISTS transactions CASCADE;
DROP TABLE IF EXISTS accounts CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ============================================
-- Users Table
-- ============================================
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'TELLER', 'MANAGER')),
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    branch_code VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- ============================================
-- Customers Table
-- ============================================
CREATE TABLE customers (
    customer_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    date_of_birth DATE NOT NULL,
    national_id VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(50),
    country VARCHAR(50) DEFAULT 'Rwanda',
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    branch_code VARCHAR(10) NOT NULL,
    CONSTRAINT check_age CHECK (date_of_birth <= CURRENT_DATE - INTERVAL '18 years')
);

-- ============================================
-- Accounts Table
-- ============================================
CREATE TABLE accounts (
    account_id SERIAL PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id INTEGER NOT NULL REFERENCES customers(customer_id) ON DELETE RESTRICT,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('SAVINGS', 'CHECKING', 'LOAN')),
    balance NUMERIC(15, 2) DEFAULT 0.00 CHECK (balance >= 0),
    currency VARCHAR(3) DEFAULT 'RWF',
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED')),
    opened_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP,
    branch_code VARCHAR(10) NOT NULL,
    interest_rate NUMERIC(5, 2) DEFAULT 0.00,
    CONSTRAINT check_no_overdraft CHECK (balance >= 0)
);

-- ============================================
-- Transactions Table
-- ============================================
CREATE TABLE transactions (
    transaction_id SERIAL PRIMARY KEY,
    account_id INTEGER NOT NULL REFERENCES accounts(account_id) ON DELETE RESTRICT,
    transaction_type VARCHAR(30) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'LOAN_DISBURSEMENT', 'LOAN_PAYMENT')),
    amount NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
    balance_after NUMERIC(15, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description TEXT,
    performed_by_user_id INTEGER REFERENCES users(user_id),
    status VARCHAR(20) DEFAULT 'COMPLETED' CHECK (status IN ('COMPLETED', 'PENDING', 'FAILED', 'REVERSED')),
    related_account_id INTEGER REFERENCES accounts(account_id),
    reference_number VARCHAR(50) UNIQUE,
    branch_code VARCHAR(10) NOT NULL
);

-- ============================================
-- Indexes for Performance
-- ============================================
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_branch ON users(branch_code);
CREATE INDEX idx_customers_national_id ON customers(national_id);
CREATE INDEX idx_customers_branch ON customers(branch_code);
CREATE INDEX idx_accounts_number ON accounts(account_number);
CREATE INDEX idx_accounts_customer ON accounts(customer_id);
CREATE INDEX idx_accounts_branch ON accounts(branch_code);
CREATE INDEX idx_transactions_account ON transactions(account_id);
CREATE INDEX idx_transactions_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_branch ON transactions(branch_code);
CREATE INDEX idx_transactions_reference ON transactions(reference_number);

-- ============================================
-- Sample Data for Testing
-- ============================================

-- Insert default admin user (password: admin123)
-- Note: In production, use BCrypt hashed passwords
INSERT INTO users (username, password_hash, role, full_name, email, branch_code) 
VALUES ('admin', '$2a$10$YourHashedPasswordHere', 'ADMIN', 'System Administrator', 'admin@accuratebank.rw', 'HQ001');

-- Insert sample teller user (password: teller123)
INSERT INTO users (username, password_hash, role, full_name, email, branch_code) 
VALUES ('teller1', '$2a$10$YourHashedPasswordHere', 'TELLER', 'John Doe', 'john.doe@accuratebank.rw', 'BR001');

-- Insert sample manager user (password: manager123)
INSERT INTO users (username, password_hash, role, full_name, email, branch_code) 
VALUES ('manager1', '$2a$10$YourHashedPasswordHere', 'MANAGER', 'Jane Smith', 'jane.smith@accuratebank.rw', 'BR001');

-- Insert sample customers
INSERT INTO customers (first_name, last_name, date_of_birth, national_id, email, phone_number, address, city, branch_code)
VALUES 
('Alice', 'Mukamana', '1990-05-15', '1199080001234567', 'alice.mukamana@email.com', '0788123456', 'KN 5 Ave', 'Kigali', 'BR001'),
('Bob', 'Nkunda', '1985-08-22', '1198580002345678', 'bob.nkunda@email.com', '0788234567', 'KG 10 St', 'Kigali', 'BR001');

-- Insert sample accounts
INSERT INTO accounts (account_number, customer_id, account_type, balance, branch_code, interest_rate)
VALUES 
('ACC001000000001', 1, 'SAVINGS', 500000.00, 'BR001', 5.00),
('ACC001000000002', 1, 'CHECKING', 250000.00, 'BR001', 0.50),
('ACC001000000003', 2, 'SAVINGS', 1000000.00, 'BR001', 5.00);

-- Insert sample transactions
INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, performed_by_user_id, reference_number, branch_code)
VALUES 
(1, 'DEPOSIT', 500000.00, 500000.00, 'Initial deposit', 2, 'TXN20250110001', 'BR001'),
(2, 'DEPOSIT', 250000.00, 250000.00, 'Initial deposit', 2, 'TXN20250110002', 'BR001'),
(3, 'DEPOSIT', 1000000.00, 1000000.00, 'Initial deposit', 2, 'TXN20250110003', 'BR001');

-- ============================================
-- Business Rules Implementation Notes
-- ============================================
-- 1. No Overdrafts: Implemented via CHECK constraint on accounts.balance >= 0
-- 2. Unique Account Number: Implemented via UNIQUE constraint on accounts.account_number
-- 3. Branch-Specific Transactions: Enforced via branch_code fields and application logic
-- 4. Role-Based Access: Implemented via CHECK constraint on users.role
-- 5. Minimum Deposit Check: Implemented via CHECK constraint on transactions.amount > 0

-- ============================================
-- Views for Reporting
-- ============================================

-- View: Account Summary with Customer Information
CREATE VIEW view_account_summary AS
SELECT 
    a.account_id,
    a.account_number,
    a.account_type,
    a.balance,
    a.status,
    c.customer_id,
    c.first_name || ' ' || c.last_name AS customer_name,
    c.email AS customer_email,
    c.phone_number,
    a.branch_code
FROM accounts a
JOIN customers c ON a.customer_id = c.customer_id;

-- View: Transaction History with Account Details
CREATE VIEW view_transaction_history AS
SELECT 
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.balance_after,
    t.transaction_date,
    t.description,
    t.status,
    t.reference_number,
    a.account_number,
    c.first_name || ' ' || c.last_name AS customer_name,
    u.full_name AS performed_by,
    t.branch_code
FROM transactions t
JOIN accounts a ON t.account_id = a.account_id
JOIN customers c ON a.customer_id = c.customer_id
LEFT JOIN users u ON t.performed_by_user_id = u.user_id;

-- ============================================
-- End of Schema
-- ============================================
