package com.banking.terminal.service;

import com.banking.terminal.dto.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class MockBankingService {

    // Моковые данные для демонстрации
    private final Map<String, AccountResponse> accounts = new HashMap<>();
    private final Map<String, String> cardToAccount = new HashMap<>();

    public MockBankingService() {
        initializeMockData();
    }

    private void initializeMockData() {
        // Создаем тестовые счета
        AccountResponse account1 = new AccountResponse();
        account1.setId(1L);
        account1.setAccountNumber("40817810123456789012");
        account1.setCustomerName("Иванов Иван Иванович");
        account1.setBalance(new BigDecimal("50000.00"));
        account1.setAccountType("CHECKING");
        account1.setStatus("ACTIVE");
        account1.setCreatedAt(LocalDateTime.now().minusDays(30));
        account1.setLastTransactionAt(LocalDateTime.now().minusHours(2));

        AccountResponse account2 = new AccountResponse();
        account2.setId(2L);
        account2.setAccountNumber("40817810987654321098");
        account2.setCustomerName("Петров Петр Петрович");
        account2.setBalance(new BigDecimal("25000.00"));
        account2.setAccountType("SAVINGS");
        account2.setStatus("ACTIVE");
        account2.setCreatedAt(LocalDateTime.now().minusDays(15));
        account2.setLastTransactionAt(LocalDateTime.now().minusDays(1));

        AccountResponse account3 = new AccountResponse();
        account3.setId(3L);
        account3.setAccountNumber("40817810111111111111");
        account3.setCustomerName("Сидоров Сидор Сидорович");
        account3.setBalance(new BigDecimal("100000.00"));
        account3.setAccountType("CHECKING");
        account3.setStatus("ACTIVE");
        account3.setCreatedAt(LocalDateTime.now().minusDays(60));
        account3.setLastTransactionAt(LocalDateTime.now().minusMinutes(30));

        accounts.put("40817810123456789012", account1);
        accounts.put("40817810987654321098", account2);
        accounts.put("40817810111111111111", account3);

        // Связываем карты со счетами
        cardToAccount.put("1234567890123456", "40817810123456789012");
        cardToAccount.put("2345678901234567", "40817810987654321098");
        cardToAccount.put("3456789012345678", "40817810111111111111");
    }

    public boolean authenticateCard(String cardNumber, String pin) {
        // Простая проверка PIN (в реальной системе - хеширование)
        return cardToAccount.containsKey(cardNumber) && "1234".equals(pin);
    }

    public AccountResponse getAccountByCard(String cardNumber) {
        String accountNumber = cardToAccount.get(cardNumber);
        if (accountNumber != null) {
            return accounts.get(accountNumber);
        }
        return null;
    }

    public TransactionResponse processWithdrawal(String cardNumber, BigDecimal amount) {
        AccountResponse account = getAccountByCard(cardNumber);
        if (account == null) {
            return createErrorResponse("Счет не найден");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            return createErrorResponse("Недостаточно средств");
        }

        // Обновляем баланс
        account.setBalance(account.getBalance().subtract(amount));
        account.setLastTransactionAt(LocalDateTime.now());

        return createSuccessResponse("CASH_WITHDRAWAL", amount, account.getBalance());
    }

    public TransactionResponse processDeposit(String cardNumber, BigDecimal amount) {
        AccountResponse account = getAccountByCard(cardNumber);
        if (account == null) {
            return createErrorResponse("Счет не найден");
        }

        // Обновляем баланс
        account.setBalance(account.getBalance().add(amount));
        account.setLastTransactionAt(LocalDateTime.now());

        return createSuccessResponse("CASH_DEPOSIT", amount, account.getBalance());
    }

    public TransactionResponse processTransfer(String fromCardNumber, String toAccountNumber, BigDecimal amount) {
        AccountResponse fromAccount = getAccountByCard(fromCardNumber);
        if (fromAccount == null) {
            return createErrorResponse("Счет отправителя не найден");
        }

        AccountResponse toAccount = accounts.get(toAccountNumber);
        if (toAccount == null) {
            return createErrorResponse("Счет получателя не найден");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            return createErrorResponse("Недостаточно средств");
        }

        // Выполняем перевод
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        fromAccount.setLastTransactionAt(LocalDateTime.now());
        toAccount.setLastTransactionAt(LocalDateTime.now());

        return createSuccessResponse("TRANSFER", amount, fromAccount.getBalance());
    }

    private TransactionResponse createSuccessResponse(String transactionType, BigDecimal amount, BigDecimal newBalance) {
        TransactionResponse response = new TransactionResponse();
        response.setSuccess(true);
        response.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        response.setTransactionType(transactionType);
        response.setAmount(amount);
        response.setStatus("COMPLETED");
        response.setMessage("Операция выполнена успешно");
        response.setTimestamp(LocalDateTime.now());
        response.setNewBalance(newBalance);
        return response;
    }

    private TransactionResponse createErrorResponse(String message) {
        TransactionResponse response = new TransactionResponse();
        response.setSuccess(false);
        response.setStatus("FAILED");
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }
}


