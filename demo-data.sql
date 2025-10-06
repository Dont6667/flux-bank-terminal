-- Демонстрационные данные для банковской системы

-- Создание тестовых счетов
INSERT INTO accounts (account_number, customer_id, customer_name, balance, credit_limit, account_type, status, is_blocked, created_at) VALUES
('40817810123456789012', 'CUST001', 'Иванов Иван Иванович', 50000.00, 100000.00, 'CHECKING', 'ACTIVE', false, NOW()),
('40817810987654321098', 'CUST002', 'Петров Петр Петрович', 25000.00, 50000.00, 'SAVINGS', 'ACTIVE', false, NOW()),
('40817810111111111111', 'CUST003', 'Сидоров Сидор Сидорович', 100000.00, 200000.00, 'CHECKING', 'ACTIVE', false, NOW()),
('40817810222222222222', 'CUST004', 'Козлов Козел Козлович', 0.00, 0.00, 'CHECKING', 'BLOCKED', true, NOW());

-- Создание тестовых карт
INSERT INTO cards (card_number, account_id, card_holder_name, pin_hash, expiry_date, status, is_blocked, created_at) VALUES
('1234567890123456', 1, 'ИВАНОВ И.И.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false, NOW()),
('2345678901234567', 2, 'ПЕТРОВ П.П.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false, NOW()),
('3456789012345678', 3, 'СИДОРОВ С.С.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'ACTIVE', false, NOW()),
('4567890123456789', 4, 'КОЗЛОВ К.К.', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '2025-12-31', 'BLOCKED', true, NOW());

-- Создание тестовых транзакций
INSERT INTO transactions (transaction_id, from_account_id, to_account_id, amount, transaction_type, status, description, created_at) VALUES
('TXN001', 1, NULL, 1000.00, 'DEPOSIT', 'COMPLETED', 'Пополнение счета', NOW() - INTERVAL '1 day'),
('TXN002', 1, 2, 500.00, 'TRANSFER', 'COMPLETED', 'Перевод на счет Петрова', NOW() - INTERVAL '2 hours'),
('TXN003', 2, NULL, 200.00, 'WITHDRAWAL', 'COMPLETED', 'Снятие наличных', NOW() - INTERVAL '1 hour'),
('TXN004', 3, 1, 2000.00, 'TRANSFER', 'COMPLETED', 'Перевод от Сидорова', NOW() - INTERVAL '30 minutes');

-- PIN коды для тестирования (все: 1234)
-- Хеш для PIN "1234": $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi

-- Тестовые данные для демонстрации:
-- Карта: 1234567890123456, PIN: 1234 (Иванов И.И., баланс: 50000₽)
-- Карта: 2345678901234567, PIN: 1234 (Петров П.П., баланс: 25000₽)  
-- Карта: 3456789012345678, PIN: 1234 (Сидоров С.С., баланс: 100000₽)
-- Карта: 4567890123456789, PIN: 1234 (Козлов К.К., заблокирована)


