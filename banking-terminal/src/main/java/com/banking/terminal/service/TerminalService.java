package com.banking.terminal.service;

import com.banking.terminal.console.TerminalConsole;
import com.banking.terminal.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class TerminalService {

    private final TerminalConsole console;
    private WebClient webClient;
    private final MockBankingService mockBankingService;

    @Value("${banking.api.base-url:http://localhost:8080}")
    private String apiBaseUrl;

    @Autowired
    public TerminalService(TerminalConsole console, MockBankingService mockBankingService) {
        this.console = console;
        this.mockBankingService = mockBankingService;
    }

    @PostConstruct
    private void initWebClient() {
        // Инициализируем WebClient после инъекции @Value
        String baseUrl = (apiBaseUrl != null && !apiBaseUrl.isBlank()) ? apiBaseUrl : "http://localhost:8080";
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void startTerminal() {
        console.printHeader();
        
        while (true) {
            console.printMainMenu();
            String choice = console.readInput();
            
            switch (choice) {
                case "1":
                    handleCardInsertion();
                    break;
                case "2":
                    handleNewCardRegistration();
                    break;
                case "3":
                    handleShopMenu();
                    break;
                case "4":
                    console.printMessage("Спасибо за использование банковского терминала!");
                    return;
                default:
                    console.printError("Неверный выбор. Попробуйте снова.");
                    console.waitForEnter();
            }
        }
    }

    private void handleCardInsertion() {
        console.clearScreen();
        console.printMessage("Вставьте карту в терминал...");
        console.waitForEnter();
        
        String cardNumber = console.readCardNumber();
        if (!validateCardNumber(cardNumber)) {
            console.printError("Неверный номер карты");
            console.waitForEnter();
            return;
        }

        console.printMessage("Карта принята. Введите PIN код.");
        String pin = console.readPassword();
        
        if (authenticateCard(cardNumber, pin)) {
            handleCardOperations(cardNumber);
        } else {
            console.printError("Неверный PIN код");
            console.waitForEnter();
        }
    }

    private void handleCardOperations(String cardNumber) {
        while (true) {
            console.clearScreen();
            console.printCardMenu();
            String choice = console.readInput();
            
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
                    console.printMessage("Карта возвращена. Спасибо!");
                    return;
                default:
                    console.printError("Неверный выбор. Попробуйте снова.");
                    console.waitForEnter();
            }
        }
    }

    private boolean validateCardNumber(String cardNumber) {
        // Простая валидация номера карты (алгоритм Луна)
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

    private boolean authenticateCard(String cardNumber, String pin) {
        try {
            // Сначала пробуем через API
            CardAuthRequest request = new CardAuthRequest(cardNumber, pin);
            
            CardAuthResponse response = webClient.post()
                    .uri("/api/v1/cards/authenticate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(CardAuthResponse.class)
                    .block();
            
            return response != null && response.isSuccess();
        } catch (Exception e) {
            // Если API недоступен, используем моковый сервис
            console.printMessage("Используется демо-режим (API недоступен)");
            return mockBankingService.authenticateCard(cardNumber, pin);
        }
    }

    private void checkBalance(String cardNumber) {
        try {
            console.printLoading();
            
            AccountResponse account = webClient.get()
                    .uri("/api/v1/accounts/card/{cardNumber}", cardNumber)
                    .retrieve()
                    .bodyToMono(AccountResponse.class)
                    .block();
            
            if (account != null) {
                console.printBalance(account.getAccountNumber(), account.getBalance().toString());
            } else {
                console.printError("Не удалось получить информацию о счете");
            }
        } catch (Exception e) {
            // Если API недоступен, используем моковый сервис
            AccountResponse account = mockBankingService.getAccountByCard(cardNumber);
            if (account != null) {
                console.printBalance(account.getAccountNumber(), account.getBalance().toString());
            } else {
                console.printError("Счет не найден");
            }
        }
        
        console.waitForEnter();
    }

    private void withdrawCash(String cardNumber) {
        String amountStr = console.readAmount();
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                console.printError("Сумма должна быть больше нуля");
                console.waitForEnter();
                return;
            }
            
            console.printLoading();
            
            TransactionResponse response;
            try {
                TransactionRequest request = new TransactionRequest(cardNumber, amount, "CASH_WITHDRAWAL");
                
                response = webClient.post()
                        .uri("/api/v1/transactions/withdraw")
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(TransactionResponse.class)
                        .block();
            } catch (Exception e) {
                // Если API недоступен, используем моковый сервис
                response = mockBankingService.processWithdrawal(cardNumber, amount);
            }
            
            if (response != null && response.isSuccess()) {
                console.printSuccess("Операция выполнена успешно");
                console.printTransaction("Снятие наличных", amount.toString(), "Успешно");
                printReceipt(response);
            } else {
                console.printError("Ошибка выполнения операции: " + 
                    (response != null ? response.getMessage() : "Неизвестная ошибка"));
            }
        } catch (NumberFormatException e) {
            console.printError("Неверный формат суммы");
        } catch (Exception e) {
            console.printError("Ошибка снятия средств: " + e.getMessage());
        }
        
        console.waitForEnter();
    }

    private void depositCash(String cardNumber) {
        String amountStr = console.readAmount();
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                console.printError("Сумма должна быть больше нуля");
                console.waitForEnter();
                return;
            }
            
            console.printMessage("Вставьте купюры в купюроприемник...");
            console.waitForEnter();
            console.printLoading();
            
            TransactionRequest request = new TransactionRequest(cardNumber, amount, "CASH_DEPOSIT");
            
            TransactionResponse response = webClient.post()
                    .uri("/api/v1/transactions/deposit")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(TransactionResponse.class)
                    .block();
            
            if (response != null && response.isSuccess()) {
                console.printSuccess("Операция выполнена успешно");
                console.printTransaction("Пополнение счета", amount.toString(), "Успешно");
                printReceipt(response);
            } else {
                console.printError("Ошибка выполнения операции");
            }
        } catch (NumberFormatException e) {
            console.printError("Неверный формат суммы");
        } catch (Exception e) {
            console.printError("Ошибка пополнения счета: " + e.getMessage());
        }
        
        console.waitForEnter();
    }

    private void transferMoney(String cardNumber) {
        String targetAccount = console.readAccountNumber();
        String amountStr = console.readAmount();
        
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                console.printError("Сумма должна быть больше нуля");
                console.waitForEnter();
                return;
            }
            
            console.printLoading();
            
            TransferRequest request = new TransferRequest(cardNumber, targetAccount, amount);
            
            TransactionResponse response = webClient.post()
                    .uri("/api/v1/transactions/transfer")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(TransactionResponse.class)
                    .block();
            
            if (response != null && response.isSuccess()) {
                console.printSuccess("Перевод выполнен успешно");
                console.printTransaction("Перевод", amount.toString(), "Успешно");
                printReceipt(response);
            } else {
                console.printError("Ошибка выполнения перевода");
            }
        } catch (NumberFormatException e) {
            console.printError("Неверный формат суммы");
        } catch (Exception e) {
            console.printError("Ошибка перевода: " + e.getMessage());
        }
        
        console.waitForEnter();
    }

    private void getStatement(String cardNumber) {
        try {
            console.printLoading();
            
            // Здесь должен быть запрос к API для получения выписки
            console.printMessage("Выписка по счету за последние 10 операций:");
            console.printMessage("Дата | Операция | Сумма | Баланс");
            console.printMessage("----------------------------------------");
            console.printMessage("2024-01-15 | Пополнение | +1000.00 | 5000.00");
            console.printMessage("2024-01-14 | Снятие | -500.00 | 4000.00");
            console.printMessage("2024-01-13 | Перевод | -200.00 | 4500.00");
            
        } catch (Exception e) {
            console.printError("Ошибка получения выписки: " + e.getMessage());
        }
        
        console.waitForEnter();
    }

    private void changePin(String cardNumber) {
        console.printMessage("Изменение PIN кода");
        String currentPin = console.readPassword();
        String newPin = console.readInput("Введите новый PIN код: ");
        String confirmPin = console.readInput("Подтвердите новый PIN код: ");
        
        if (!newPin.equals(confirmPin)) {
            console.printError("PIN коды не совпадают");
            console.waitForEnter();
            return;
        }
        
        if (newPin.length() != 4) {
            console.printError("PIN код должен содержать 4 цифры");
            console.waitForEnter();
            return;
        }
        
        console.printLoading();
        console.printSuccess("PIN код изменен успешно");
        console.waitForEnter();
    }

    private void blockCard(String cardNumber) {
        console.printMessage("Блокировка карты");
        String confirm = console.readInput("Вы уверены? (да/нет): ");
        
        if ("да".equalsIgnoreCase(confirm) || "yes".equalsIgnoreCase(confirm)) {
            console.printLoading();
            console.printSuccess("Карта заблокирована");
        } else {
            console.printMessage("Операция отменена");
        }
        
        console.waitForEnter();
    }

    private void handleNewCardRegistration() {
        console.clearScreen();
        console.printMessage("=== РЕГИСТРАЦИЯ НОВОЙ КАРТЫ ===");
        
        String customerName = console.readInput("Введите ФИО: ");
        if (!isValidFullName(customerName)) {
            console.printError("Некорректное ФИО. Пример: Иванов Иван Иванович");
            console.waitForEnter();
            return;
        }

        String phoneInput = console.readInput("Введите номер телефона: ");
        String phone = normalizePhone(phoneInput);
        if (!isValidRuPhone(phone)) {
            console.printError("Некорректный номер. Используйте формат +7XXXXXXXXXX");
            console.waitForEnter();
            return;
        }
        
        console.printMessage("Выберите тип счета:");
        console.printMessage("1. Расчетный счет");
        console.printMessage("2. Сберегательный счет");
        String accountTypeChoice = console.readInput();
        
        String accountType = accountTypeChoice.equals("1") ? "CHECKING" : "SAVINGS";
        
        String balanceStr = console.readInput("Введите начальный баланс: ");
        BigDecimal initialBalance;
        try {
            initialBalance = new BigDecimal(balanceStr);
            if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
                console.printError("Начальный баланс не может быть отрицательным");
                console.waitForEnter();
                return;
            }
        } catch (NumberFormatException e) {
            console.printError("Неверный формат суммы");
            console.waitForEnter();
            return;
        }
        
        // Генерируем номера
        String accountNumber = generateAccountNumber();
        String cardNumber = generateCardNumber();
        String pin = "1234"; // По умолчанию
        
        console.printMessage("\n=== ИНФОРМАЦИЯ О НОВОМ СЧЕТЕ ===");
        console.printMessage("Номер счета: " + accountNumber);
        console.printMessage("Номер карты: " + cardNumber);
        console.printMessage("PIN код: " + pin);
        console.printMessage("Начальный баланс: " + initialBalance + " ₽");
        console.printMessage("\nВАЖНО: Запомните PIN код! Он понадобится для доступа к счету.");
        
        String confirm = console.readInput("Подтвердить создание счета? (y/yes/д/да) : ");
        
        if (isYes(confirm)) {
            try {
                // Создаем счет через API
                CreateAccountRequest accountRequest = new CreateAccountRequest();
                accountRequest.setAccountNumber(accountNumber);
                accountRequest.setCustomerId("CUST" + System.currentTimeMillis());
                accountRequest.setCustomerName(customerName);
                accountRequest.setAccountType(accountType);
                accountRequest.setInitialBalance(initialBalance);
                
                AccountResponse account = webClient.post()
                        .uri("/api/v1/accounts")
                        .bodyValue(accountRequest)
                        .retrieve()
                        .bodyToMono(AccountResponse.class)
                        .block();
                
                if (account != null) {
                    // Создаем карту
                    CreateCardRequest cardRequest = new CreateCardRequest();
                    cardRequest.setCardNumber(cardNumber);
                    cardRequest.setAccountId(account.getId());
                    cardRequest.setCardHolderName(customerName.toUpperCase());
                    cardRequest.setPin(pin);
                    cardRequest.setExpiryDate(java.time.LocalDate.now().plusYears(3));
                    
                    CardResponse card = webClient.post()
                            .uri("/api/v1/cards")
                            .bodyValue(cardRequest)
                            .retrieve()
                            .bodyToMono(CardResponse.class)
                            .block();
                    
                    if (card != null) {
                        console.printSuccess("Счет и карта успешно созданы!");
                        console.printMessage("Теперь вы можете использовать карту для операций.");
                    }
                }
            } catch (Exception e) {
                console.printError("Ошибка создания счета: " + e.getMessage());
            }
        } else {
            console.printMessage("Создание счета отменено.");
        }
        
        console.waitForEnter();
    }

    private boolean isYes(String value) {
        if (value == null) return false;
        String v = value.trim().toLowerCase();
        // Разрешаем варианты и начинающиеся символы; пустой ввод трактуем как "да"
        if (v.isEmpty()) return true;
        // Частые варианты: y/yes/д/да/у (учитываем первые буквы)
        return v.startsWith("y") || v.startsWith("yes") || v.startsWith("д") || v.startsWith("да") || v.startsWith("у");
    }

    private boolean isValidFullName(String fullName) {
        if (fullName == null) return false;
        String v = fullName.trim().replaceAll("\\s+", " ");
        
        // Отладочная информация
        System.out.println("DEBUG: Проверяем ФИО: '" + v + "'");
        System.out.println("DEBUG: Длина: " + v.length());
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            System.out.println("DEBUG: Символ " + i + ": '" + c + "' (код: " + (int)c + ")");
        }
        
        // Допускаем 2 или 3 слова (Фамилия Имя [Отчество]),
        // каждая часть: Заглавная + строчные кириллица/дефис
        // Используем явные диапазоны кириллических символов
        boolean result = v.matches("^[А-ЯЁ][а-яё-]+\\s+[А-ЯЁ][а-яё-]+(\\s+[А-ЯЁ][а-яё-]+)?$");
        System.out.println("DEBUG: Результат валидации: " + result);
        
        // Дополнительная проверка - попробуем более простой паттерн
        boolean simpleResult = v.matches("^[А-ЯЁа-яё\\s-]+$");
        System.out.println("DEBUG: Простая проверка (только кириллица): " + simpleResult);
        
        return result;
    }

    private String normalizePhone(String phone) {
        if (phone == null) return "";
        String p = phone.replaceAll("[\\s()-]", "");
        // Приводим 8XXXXXXXXXX к +7XXXXXXXXXX
        if (p.matches("^8\\d{10}$")) {
            return "+7" + p.substring(1);
        }
        if (p.matches("^7\\d{10}$")) {
            return "+" + p;
        }
        return p;
    }

    private boolean isValidRuPhone(String phone) {
        // Допускаем только +7XXXXXXXXXX
        return phone != null && phone.matches("^\\+7\\d{10}$");
    }
    
    private void handleShopMenu() {
        console.clearScreen();
        console.printMessage("=== МАГАЗИН ===");
        console.printMessage("1. Пачка сигарет Marlboro - 150₽");
        console.printMessage("2. Пачка сигарет Winston - 140₽");
        console.printMessage("3. Пачка сигарет Parliament - 160₽");
        console.printMessage("4. Кофе Starbucks - 200₽");
        console.printMessage("5. Пицца Margherita - 450₽");
        console.printMessage("6. Бутылка воды - 50₽");
        console.printMessage("7. Шоколад Snickers - 80₽");
        console.printMessage("8. Жевательная резинка - 30₽");
        console.printMessage("9. Назад в главное меню");
        
        String choice = console.readInput("Выберите товар: ");
        
        if (choice.matches("[1-8]")) {
            purchaseItem(Integer.parseInt(choice));
        } else if (choice.equals("9")) {
            return;
        } else {
            console.printError("Неверный выбор!");
            console.waitForEnter();
        }
    }
    
    private void purchaseItem(int itemChoice) {
        String[] items = {
            "Пачка сигарет Marlboro", "Пачка сигарет Winston", "Пачка сигарет Parliament",
            "Кофе Starbucks", "Пицца Margherita", "Бутылка воды", 
            "Шоколад Snickers", "Жевательная резинка"
        };
        BigDecimal[] prices = {
            new BigDecimal("150"), new BigDecimal("140"), new BigDecimal("160"),
            new BigDecimal("200"), new BigDecimal("450"), new BigDecimal("50"),
            new BigDecimal("80"), new BigDecimal("30")
        };
        
        String itemName = items[itemChoice - 1];
        BigDecimal price = prices[itemChoice - 1];
        
        console.printMessage("\n=== ПОКУПКА: " + itemName + " ===");
        console.printMessage("Цена: " + price + " ₽");
        
        String confirm = console.readInput("Подтвердить покупку? (y/n): ");
        
        if ("y".equalsIgnoreCase(confirm)) {
            // Для покупки нужна карта
            String cardNumber = console.readCardNumber();
            if (!validateCardNumber(cardNumber)) {
                console.printError("Неверный номер карты");
                console.waitForEnter();
                return;
            }
            
            String pin = console.readPassword();
            
            if (authenticateCard(cardNumber, pin)) {
                try {
                    // Получаем информацию о счете
                    AccountResponse account = webClient.get()
                            .uri("/api/v1/accounts/card/{cardNumber}", cardNumber)
                            .retrieve()
                            .bodyToMono(AccountResponse.class)
                            .block();
                    
                    if (account != null) {
                        // Обрабатываем покупку через API
                        TransactionResponse response = webClient.post()
                                .uri("/api/v1/transactions/purchase?accountId=" + account.getId() + 
                                    "&amount=" + price + "&description=Покупка: " + itemName)
                                .retrieve()
                                .bodyToMono(TransactionResponse.class)
                                .block();
                        
                        if (response != null && response.getStatus().equals("COMPLETED")) {
                            console.printSuccess("Покупка успешно совершена!");
                            console.printMessage("Списано: " + response.getAmount() + " ₽");
                            console.printMessage("Новый баланс: " + response.getNewBalance() + " ₽");
                            console.printMessage("ID транзакции: " + response.getTransactionId());
                            printReceipt(response);
                        } else {
                            console.printError("Ошибка при совершении покупки!");
                        }
                    } else {
                        console.printError("Счет не найден");
                    }
                } catch (Exception e) {
                    console.printError("Ошибка подключения к банковской системе: " + e.getMessage());
                }
            } else {
                console.printError("Неверный PIN код или карта заблокирована!");
            }
        } else {
            console.printMessage("Покупка отменена.");
        }
        
        console.waitForEnter();
    }
    
    private String generateAccountNumber() {
        return "40817810" + String.format("%012d", System.currentTimeMillis() % 1000000000000L);
    }
    
    private String generateCardNumber() {
        return String.format("%016d", System.currentTimeMillis() % 10000000000000000L);
    }

    private void printReceipt(TransactionResponse response) {
        StringBuilder receipt = new StringBuilder();
        receipt.append("БАНКОВСКИЙ ТЕРМИНАЛ\n");
        receipt.append("Дата: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        receipt.append("Операция: ").append(response.getTransactionType()).append("\n");
        receipt.append("Сумма: ").append(response.getAmount()).append(" ₽\n");
        receipt.append("Статус: ").append(response.getStatus()).append("\n");
        receipt.append("Номер транзакции: ").append(response.getTransactionId()).append("\n");
        
        console.printReceipt(receipt.toString());
    }
}
