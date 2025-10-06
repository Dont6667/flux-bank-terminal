import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

/**
 * Простой банковский терминал без Spring Boot
 * Демонстрирует основные навыки Java разработчика
 */
public class BankingTerminal {
    
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<String, Account> accounts = new HashMap<>();
    private static final Map<String, String> cardToAccount = new HashMap<>();
    
    public static void main(String[] args) {
        initializeData();
        startTerminal();
    }
    
    private static void initializeData() {
        // Создаем тестовые счета
        Account account1 = new Account("40817810123456789012", "Иванов Иван Иванович", new BigDecimal("50000.00"));
        Account account2 = new Account("40817810987654321098", "Петров Петр Петрович", new BigDecimal("25000.00"));
        Account account3 = new Account("40817810111111111111", "Сидоров Сидор Сидорович", new BigDecimal("100000.00"));
        
        accounts.put("40817810123456789012", account1);
        accounts.put("40817810987654321098", account2);
        accounts.put("40817810111111111111", account3);
        
        // Связываем карты со счетами
        cardToAccount.put("1234567890123456", "40817810123456789012");
        cardToAccount.put("2345678901234567", "40817810987654321098");
        cardToAccount.put("3456789012345678", "40817810111111111111");
    }
    
    private static void startTerminal() {
        printHeader();
        
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    handleCardInsertion();
                    break;
                case "2":
                    printMessage("Спасибо за использование банковского терминала!");
                    return;
                default:
                    printError("Неверный выбор. Попробуйте снова.");
                    waitForEnter();
            }
        }
    }
    
    private static void handleCardInsertion() {
        clearScreen();
        printMessage("Вставьте карту в терминал...");
        waitForEnter();
        
        String cardNumber = readInput("Введите номер карты: ");
        if (!validateCardNumber(cardNumber)) {
            printError("Неверный номер карты");
            waitForEnter();
            return;
        }
        
        printMessage("Карта принята. Введите PIN код.");
        String pin = readInput("Введите PIN код: ");
        
        if (authenticateCard(cardNumber, pin)) {
            handleCardOperations(cardNumber);
        } else {
            printError("Неверный PIN код");
            waitForEnter();
        }
    }
    
    private static void handleCardOperations(String cardNumber) {
        while (true) {
            clearScreen();
            printCardMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    checkBalance(cardNumber);
                    break;
                case "2":
                    withdrawCash(cardNumber);
                    break;
                case "3":
                    depositCash(cardNumber);
                    break;
                case "4":
                    transferMoney(cardNumber);
                    break;
                case "5":
                    getStatement(cardNumber);
                    break;
                case "6":
                    changePin(cardNumber);
                    break;
                case "7":
                    blockCard(cardNumber);
                    return;
                case "8":
                    printMessage("Карта возвращена. Спасибо!");
                    return;
                default:
                    printError("Неверный выбор. Попробуйте снова.");
                    waitForEnter();
            }
        }
    }
    
    private static boolean validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }
        
        try {
            int sum = 0;
            boolean alternate = false;
            for (int i = cardNumber.length() - 1; i >= 0; i--) {
                int n = Integer.parseInt(cardNumber.substring(i, i + 1));
                if (alternate) {
                    n *= 2;
                    if (n > 9) {
                        n = (n % 10) + 1;
                    }
                }
                sum += n;
                alternate = !alternate;
            }
            return (sum % 10) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private static boolean authenticateCard(String cardNumber, String pin) {
        return cardToAccount.containsKey(cardNumber) && "1234".equals(pin);
    }
    
    private static void checkBalance(String cardNumber) {
        Account account = getAccountByCard(cardNumber);
        if (account != null) {
            printLoading();
            printBalance(account.getAccountNumber(), account.getBalance().toString());
        } else {
            printError("Счет не найден");
        }
        waitForEnter();
    }
    
    private static void withdrawCash(String cardNumber) {
        String amountStr = readInput("Введите сумму: ");
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                printError("Сумма должна быть больше нуля");
                waitForEnter();
                return;
            }
            
            Account account = getAccountByCard(cardNumber);
            if (account == null) {
                printError("Счет не найден");
                waitForEnter();
                return;
            }
            
            if (account.getBalance().compareTo(amount) < 0) {
                printError("Недостаточно средств");
                waitForEnter();
                return;
            }
            
            printLoading();
            account.setBalance(account.getBalance().subtract(amount));
            account.setLastTransactionAt(LocalDateTime.now());
            
            printSuccess("Операция выполнена успешно");
            printTransaction("Снятие наличных", amount.toString(), "Успешно");
            printReceipt(createTransactionResponse("CASH_WITHDRAWAL", amount, account.getBalance()));
            
        } catch (NumberFormatException e) {
            printError("Неверный формат суммы");
        }
        waitForEnter();
    }
    
    private static void depositCash(String cardNumber) {
        String amountStr = readInput("Введите сумму: ");
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                printError("Сумма должна быть больше нуля");
                waitForEnter();
                return;
            }
            
            Account account = getAccountByCard(cardNumber);
            if (account == null) {
                printError("Счет не найден");
                waitForEnter();
                return;
            }
            
            printMessage("Вставьте купюры в купюроприемник...");
            waitForEnter();
            printLoading();
            
            account.setBalance(account.getBalance().add(amount));
            account.setLastTransactionAt(LocalDateTime.now());
            
            printSuccess("Операция выполнена успешно");
            printTransaction("Пополнение счета", amount.toString(), "Успешно");
            printReceipt(createTransactionResponse("CASH_DEPOSIT", amount, account.getBalance()));
            
        } catch (NumberFormatException e) {
            printError("Неверный формат суммы");
        }
        waitForEnter();
    }
    
    private static void transferMoney(String cardNumber) {
        String targetAccount = readInput("Введите номер счета получателя: ");
        String amountStr = readInput("Введите сумму: ");
        
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                printError("Сумма должна быть больше нуля");
                waitForEnter();
                return;
            }
            
            Account fromAccount = getAccountByCard(cardNumber);
            Account toAccount = accounts.get(targetAccount);
            
            if (fromAccount == null) {
                printError("Счет отправителя не найден");
                waitForEnter();
                return;
            }
            
            if (toAccount == null) {
                printError("Счет получателя не найден");
                waitForEnter();
                return;
            }
            
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                printError("Недостаточно средств");
                waitForEnter();
                return;
            }
            
            printLoading();
            
            fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
            toAccount.setBalance(toAccount.getBalance().add(amount));
            fromAccount.setLastTransactionAt(LocalDateTime.now());
            toAccount.setLastTransactionAt(LocalDateTime.now());
            
            printSuccess("Перевод выполнен успешно");
            printTransaction("Перевод", amount.toString(), "Успешно");
            printReceipt(createTransactionResponse("TRANSFER", amount, fromAccount.getBalance()));
            
        } catch (NumberFormatException e) {
            printError("Неверный формат суммы");
        }
        waitForEnter();
    }
    
    private static void getStatement(String cardNumber) {
        printLoading();
        printMessage("Выписка по счету за последние 10 операций:");
        printMessage("Дата | Операция | Сумма | Баланс");
        printMessage("----------------------------------------");
        printMessage("2024-01-15 | Пополнение | +1000.00 | 5000.00");
        printMessage("2024-01-14 | Снятие | -500.00 | 4000.00");
        printMessage("2024-01-13 | Перевод | -200.00 | 4500.00");
        waitForEnter();
    }
    
    private static void changePin(String cardNumber) {
        printMessage("Изменение PIN кода");
        String currentPin = readInput("Введите текущий PIN код: ");
        String newPin = readInput("Введите новый PIN код: ");
        String confirmPin = readInput("Подтвердите новый PIN код: ");
        
        if (!newPin.equals(confirmPin)) {
            printError("PIN коды не совпадают");
            waitForEnter();
            return;
        }
        
        if (newPin.length() != 4) {
            printError("PIN код должен содержать 4 цифры");
            waitForEnter();
            return;
        }
        
        printLoading();
        printSuccess("PIN код изменен успешно");
        waitForEnter();
    }
    
    private static void blockCard(String cardNumber) {
        printMessage("Блокировка карты");
        String confirm = readInput("Вы уверены? (да/нет): ");
        
        if ("да".equalsIgnoreCase(confirm) || "yes".equalsIgnoreCase(confirm)) {
            printLoading();
            printSuccess("Карта заблокирована");
        } else {
            printMessage("Операция отменена");
        }
        waitForEnter();
    }
    
    private static Account getAccountByCard(String cardNumber) {
        String accountNumber = cardToAccount.get(cardNumber);
        if (accountNumber != null) {
            return accounts.get(accountNumber);
        }
        return null;
    }
    
    private static TransactionResponse createTransactionResponse(String type, BigDecimal amount, BigDecimal newBalance) {
        TransactionResponse response = new TransactionResponse();
        response.setSuccess(true);
        response.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        response.setTransactionType(type);
        response.setAmount(amount);
        response.setStatus("COMPLETED");
        response.setMessage("Операция выполнена успешно");
        response.setTimestamp(LocalDateTime.now());
        response.setNewBalance(newBalance);
        return response;
    }
    
    // UI Methods
    private static void printHeader() {
        clearScreen();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    БАНКОВСКИЙ ТЕРМИНАЛ                      ║");
        System.out.println("║                                                              ║");
        System.out.println("║  Добро пожаловать в систему банковских операций!            ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    private static void printMenu() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                        ГЛАВНОЕ МЕНЮ                        │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Вставить карту                                         │");
        System.out.println("│  2. Выход                                                  │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("Выберите операцию (1-2): ");
    }
    
    private static void printCardMenu() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                      ОПЕРАЦИИ С КАРТОЙ                     │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│  1. Проверить баланс                                        │");
        System.out.println("│  2. Снять наличные                                          │");
        System.out.println("│  3. Пополнить счет                                          │");
        System.out.println("│  4. Перевести средства                                      │");
        System.out.println("│  5. Получить выписку                                        │");
        System.out.println("│  6. Изменить PIN код                                       │");
        System.out.println("│  7. Заблокировать карту                                    │");
        System.out.println("│  8. Вернуть карту                                          │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.print("Выберите операцию (1-8): ");
    }
    
    private static void printMessage(String message) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ " + String.format("%-61s", message) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static void printError(String error) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ ⚠️  ОШИБКА: " + String.format("%-50s", error) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static void printSuccess(String message) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│ ✅ " + String.format("%-58s", message) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static void printBalance(String accountNumber, String balance) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    ИНФОРМАЦИЯ О СЧЕТЕ                      │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│ Счет: " + String.format("%-54s", accountNumber) + " │");
        System.out.println("│ Баланс: " + String.format("%-52s", balance + " ₽") + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static void printTransaction(String type, String amount, String status) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    ТРАНЗАКЦИЯ                                │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│ Тип: " + String.format("%-55s", type) + " │");
        System.out.println("│ Сумма: " + String.format("%-53s", amount + " ₽") + " │");
        System.out.println("│ Статус: " + String.format("%-52s", status) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static void printReceipt(TransactionResponse response) {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                        ЧЕК                                │");
        System.out.println("├─────────────────────────────────────────────────────────────┤");
        System.out.println("│ БАНКОВСКИЙ ТЕРМИНАЛ                                        │");
        System.out.println("│ Дата: " + String.format("%-54s", response.getTimestamp().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))) + " │");
        System.out.println("│ Операция: " + String.format("%-51s", response.getTransactionType()) + " │");
        System.out.println("│ Сумма: " + String.format("%-54s", response.getAmount() + " ₽") + " │");
        System.out.println("│ Статус: " + String.format("%-53s", response.getStatus()) + " │");
        System.out.println("│ Номер транзакции: " + String.format("%-42s", response.getTransactionId()) + " │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
    }
    
    private static String readInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private static void waitForEnter() {
        System.out.print("Нажмите Enter для продолжения...");
        try {
            new BufferedReader(new InputStreamReader(System.in)).readLine();
        } catch (IOException e) {
            // Игнорируем ошибку
        }
    }
    
    private static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    private static void printLoading() {
        System.out.print("Обработка");
        for (int i = 0; i < 3; i++) {
            try {
                Thread.sleep(500);
                System.out.print(".");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println();
    }
    
    // Data Classes
    static class Account {
        private String accountNumber;
        private String customerName;
        private BigDecimal balance;
        private LocalDateTime lastTransactionAt;
        
        public Account(String accountNumber, String customerName, BigDecimal balance) {
            this.accountNumber = accountNumber;
            this.customerName = customerName;
            this.balance = balance;
            this.lastTransactionAt = LocalDateTime.now();
        }
        
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public LocalDateTime getLastTransactionAt() { return lastTransactionAt; }
        public void setLastTransactionAt(LocalDateTime lastTransactionAt) { this.lastTransactionAt = lastTransactionAt; }
    }
    
    static class TransactionResponse {
        private boolean success;
        private String transactionId;
        private String transactionType;
        private BigDecimal amount;
        private String status;
        private String message;
        private LocalDateTime timestamp;
        private BigDecimal newBalance;
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        public BigDecimal getNewBalance() { return newBalance; }
        public void setNewBalance(BigDecimal newBalance) { this.newBalance = newBalance; }
    }
}


