CREATE DATABASE IF NOT EXISTS finance_tracker_db;
USE finance_tracker_db;

CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    category ENUM('FOOD', 'TRAVEL', 'BILLS', 'ENTERTAINMENT', 'OTHER') NOT NULL,
    note VARCHAR(500),
    expense_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS budgets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category ENUM('FOOD', 'TRAVEL', 'BILLS', 'ENTERTAINMENT', 'OTHER') NOT NULL,
    monthly_limit DECIMAL(10,2) NOT NULL,
    month INT NOT NULL CHECK (month BETWEEN 1 AND 12),
    year INT NOT NULL,
    UNIQUE KEY unique_budget (category, month, year)
);
