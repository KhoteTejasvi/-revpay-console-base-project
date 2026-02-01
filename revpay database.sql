CREATE DATABASE revpay;
use revpay;

-- USERS TABLE
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    user_type ENUM('PERSONAL', 'BUSINESS') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    failed_attempts INT DEFAULT 0,
    account_locked BOOLEAN DEFAULT FALSE,
    security_question VARCHAR(255) DEFAULT NULL,
    security_answer VARCHAR(255) DEFAULT NULL,
    transaction_pin VARCHAR(255) DEFAULT NULL,
    notifications_enabled BOOLEAN DEFAULT TRUE
);

-- TRANSACTION TABLE 
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,

    sender_id INT NOT NULL,
    sender_name VARCHAR(100) NOT NULL,

    receiver_id INT NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,

    amount DECIMAL(10,2) NOT NULL,
    status ENUM('SUCCESS', 'FAILED', 'PENDING') NOT NULL,
    type ENUM('DEBIT', 'CREDIT') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Keys (Optional but Recommended)
    CONSTRAINT fk_sender
        FOREIGN KEY (sender_id) REFERENCES users(id),

    CONSTRAINT fk_receiver
        FOREIGN KEY (receiver_id) REFERENCES users(id)
);

-- WALLETS TABLE
 CREATE TABLE wallets (
 
    user_id INT PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    balance DECIMAL(12,2) DEFAULT 0.00,

    updated_at TIMESTAMP 
        DEFAULT CURRENT_TIMESTAMP 
        ON UPDATE CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_wallet_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- LOANS TABLE
 CREATE TABLE loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    business_id INT NOT NULL,
    business_name VARCHAR(150) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    repaid_amount DECIMAL(12,2) DEFAULT 0.00,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CLOSED') 
        DEFAULT 'PENDING',
    purpose VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_loan_business
        FOREIGN KEY (business_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- PAYMENT METHOD TABLE
 CREATE TABLE payment_methods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    card_holder_name VARCHAR(100) NOT NULL,
    card_number VARCHAR(25) NOT NULL,
    expiry_date VARCHAR(7) NOT NULL, -- Format: MM/YYYY
    card_type ENUM('DEBIT', 'CREDIT', 'VIRTUAL') NOT NULL,
    is_default BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_payment_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- NOTIFICATION TABLE 
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    type ENUM('TRANSACTION', 'REQUEST', 'SYSTEM') NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- MONEY REQUEST TABLE
 CREATE TABLE money_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    from_user_id INT NOT NULL,
    to_user_id INT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED') 
        DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Keys
    CONSTRAINT fk_request_from_user
        FOREIGN KEY (from_user_id) REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_request_to_user
        FOREIGN KEY (to_user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- INVOICE TABLE
 CREATE TABLE invoices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    business_id INT NOT NULL,
    business_name VARCHAR(150) NOT NULL,
    customer_name VARCHAR(150) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    status ENUM('PENDING', 'PAID', 'CANCELLED', 'OVERDUE') 
        DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key
    CONSTRAINT fk_invoice_business
        FOREIGN KEY (business_id) REFERENCES users(id)
        ON DELETE CASCADE
);


SELECT * FROM users;
SELECT * FROM transactions;
SELECT * FROM wallets;
SELECT * FROM loans;
SELECT * FROM payment_methods;
SELECT * FROM notifications;
SELECT * FROM money_requests;
SELECT * FROM invoices;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE invoices;
TRUNCATE TABLE loans;
TRUNCATE TABLE users;
TRUNCATE TABLE wallets;
TRUNCATE TABLE payment_methods;
TRUNCATE TABLE money_requests;
TRUNCATE TABLE notifications;
TRUNCATE TABLE transactions;
TRUNCATE TABLE cards;

SET FOREIGN_KEY_CHECKS = 1;

-- CARD YABLE
CREATE TABLE cards (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    card_number VARCHAR(255),
    expiry VARCHAR(10),
    is_default BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- PASSWORD RESET TABLE
CREATE TABLE password_reset (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    otp VARCHAR(6),
    expiry_time TIMESTAMP,
    is_used BOOLEAN DEFAULT FALSE
);





