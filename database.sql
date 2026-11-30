
CREATE DATABASE IF NOT EXISTS tradesim;

USE tradesim;

CREATE TABLE IF NOT EXISTS wallet (
    id INT PRIMARY KEY,
    balance DECIMAL(15,2) NOT NULL
);

INSERT IGNORE INTO wallet VALUES (1, 100000.00);

CREATE TABLE IF NOT EXISTS stocks (
    symbol VARCHAR(20) PRIMARY KEY,
    company_name VARCHAR(100),
    price DECIMAL(12,2)
);

INSERT IGNORE INTO stocks VALUES
('AAPL', 'Apple', 180.00),
('MSFT', 'Microsoft', 350.00),
('TSLA', 'Tesla', 230.00),
('AMZN', 'Amazon', 195.00),
('GOOGL', 'Google', 170.00);

CREATE TABLE IF NOT EXISTS portfolio (
    symbol VARCHAR(20) PRIMARY KEY,
    quantity INT NOT NULL,
    avg_price DECIMAL(12,2),
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
);

CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(20),
    trade_type VARCHAR(10),
    quantity INT,
    price DECIMAL(12,2),
    total_amount DECIMAL(15,2),
    trade_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);