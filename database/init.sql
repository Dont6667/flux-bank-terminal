-- Создание базы данных для банковской системы
CREATE DATABASE banking_system;

\c banking_system;

-- Создание таблицы счетов
CREATE TABLE accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    credit_limit DECIMAL(15,2) DEFAULT 0.00,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS', 'CREDIT')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED')),
    is_blocked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Создание таблицы карт
CREATE TABLE cards (
    id BIGSERIAL PRIMARY KEY,
    card_number VARCHAR(16) UNIQUE NOT NULL,
    account_id BIGINT REFERENCES accounts(id),
    card_holder_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED', 'EXPIRED')),
    is_blocked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Создание таблицы транзакций
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(20) UNIQUE NOT NULL,
    from_account_id BIGINT REFERENCES accounts(id),
    to_account_id BIGINT REFERENCES accounts(id),
    amount DECIMAL(15,2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'PURCHASE', 'REFUND')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED')),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- Создание таблицы товаров/услуг
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Создание таблицы покупок
CREATE TABLE purchases (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT REFERENCES transactions(id),
    product_id BIGINT REFERENCES products(id),
    quantity INTEGER DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Создание индексов для оптимизации
CREATE INDEX idx_accounts_customer_id ON accounts(customer_id);
CREATE INDEX idx_accounts_account_number ON accounts(account_number);
CREATE INDEX idx_cards_card_number ON cards(card_number);
CREATE INDEX idx_cards_account_id ON cards(account_id);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id);
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id);
CREATE INDEX idx_transactions_created_at ON transactions(created_at);
CREATE INDEX idx_purchases_transaction_id ON purchases(transaction_id);

-- Создание триггеров для обновления updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_accounts_updated_at BEFORE UPDATE ON accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cards_updated_at BEFORE UPDATE ON cards
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Вставка тестовых товаров
INSERT INTO products (name, price, category, description) VALUES
('Пачка сигарет Marlboro', 150.00, 'Tobacco', 'Сигареты Marlboro Red'),
('Пачка сигарет Winston', 140.00, 'Tobacco', 'Сигареты Winston Classic'),
('Пачка сигарет Parliament', 160.00, 'Tobacco', 'Сигареты Parliament Blue'),
('Кофе Starbucks', 200.00, 'Beverages', 'Кофе Starbucks Grande'),
('Пицца Margherita', 450.00, 'Food', 'Пицца Маргарита 30см'),
('Бутылка воды', 50.00, 'Beverages', 'Минеральная вода 0.5л'),
('Шоколад Snickers', 80.00, 'Sweets', 'Шоколадный батончик'),
('Жевательная резинка', 30.00, 'Sweets', 'Орбит без сахара');

-- Вставка демонстрационных данных
INSERT INTO accounts (account_number, customer_id, customer_name, balance, credit_limit, account_type, status, is_blocked) VALUES
('40817810123456789012', 'CUST001', 'Иванов Иван Иванович', 50000.00, 100000.00, 'CHECKING', 'ACTIVE', false),
('40817810987654321098', 'CUST002', 'Петров Петр Петрович', 25000.00, 50000.00, 'SAVINGS', 'ACTIVE', false),
('40817810111111111111', 'CUST003', 'Сидоров Сидор Сидорович', 100000.00, 200000.00, 'CHECKING', 'ACTIVE', false),
('40817810222222222222', 'CUST004', 'Козлов Козел Козлович', 0.00, 0.00, 'CHECKING', 'BLOCKED', true);

-- Вставка тестовых карт (PIN для всех: 1234)
INSERT INTO cards (card_number, account_id, card_holder_name, pin_hash, expiry_date, status, is_blocked) VALUES
('1234567890123456', 1, 'ИВАНОВ И.И.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false),
('2345678901234567', 2, 'ПЕТРОВ П.П.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false),
('3456789012345678', 3, 'СИДОРОВ С.С.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false),
('4567890123456789', 4, 'КОЗЛОВ К.К.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'BLOCKED', true);

-- Вставка тестовых транзакций
INSERT INTO transactions (transaction_id, from_account_id, to_account_id, amount, transaction_type, status, description, created_at, completed_at) VALUES
('TXN001', 1, NULL, 1000.00, 'DEPOSIT', 'COMPLETED', 'Пополнение счета', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),
('TXN002', 1, 2, 500.00, 'TRANSFER', 'COMPLETED', 'Перевод на счет Петрова', NOW() - INTERVAL '2 hours', NOW() - INTERVAL '2 hours'),
('TXN003', 2, NULL, 200.00, 'WITHDRAWAL', 'COMPLETED', 'Снятие наличных', NOW() - INTERVAL '1 hour', NOW() - INTERVAL '1 hour'),
('TXN004', 3, 1, 2000.00, 'TRANSFER', 'COMPLETED', 'Перевод от Сидорова', NOW() - INTERVAL '30 minutes', NOW() - INTERVAL '30 minutes'),
('TXN005', 1, NULL, 150.00, 'PURCHASE', 'COMPLETED', 'Покупка сигарет Marlboro', NOW() - INTERVAL '15 minutes', NOW() - INTERVAL '15 minutes');

-- Связываем покупку с транзакцией
INSERT INTO purchases (transaction_id, product_id, quantity, unit_price, total_price) VALUES
(5, 1, 1, 150.00, 150.00);
