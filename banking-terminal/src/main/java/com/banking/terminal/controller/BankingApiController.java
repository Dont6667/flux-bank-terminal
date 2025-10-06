package com.banking.terminal.controller;

import com.banking.terminal.entity.Transaction;
import com.banking.terminal.entity.User;
import com.banking.terminal.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BankingApiController {

    private final DatabaseService databaseService;

    @Autowired
    public BankingApiController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    // Аутентификация через базу данных
    @PostMapping("/auth")
    public ResponseEntity<?> authenticateCard(@RequestBody Map<String, String> request) {
        try {
            String cardNumber = request.get("cardNumber");
            String pin = request.get("pin");
            
            Optional<User> user = databaseService.authenticateUser(cardNumber, pin);
            if (user.isPresent()) {
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Аутентификация успешна",
                    "user", Map.of(
                        "fullName", user.get().getFullName(),
                        "cardNumber", user.get().getCardNumber(),
                        "balance", user.get().getBalance()
                    )
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Неверный номер карты или PIN"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Проверка баланса
    @GetMapping("/balance/{cardNumber}")
    public ResponseEntity<?> getBalance(@PathVariable String cardNumber) {
        try {
            Optional<User> user = databaseService.getUserByCardNumber(cardNumber);
            if (user.isPresent()) {
                return ResponseEntity.ok(Map.of(
                    "balance", user.get().getBalance(),
                    "accountNumber", user.get().getAccountNumber(),
                    "cardNumber", cardNumber,
                    "fullName", user.get().getFullName()
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Карта не найдена"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Снятие наличных
    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> request) {
        try {
            String cardNumber = (String) request.get("cardNumber");
            Double amount = Double.valueOf(request.get("amount").toString());
            
            Optional<User> userOpt = databaseService.getUserByCardNumber(cardNumber);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                double newBalance = user.getBalance() - amount;
                if (newBalance < 0) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Недостаточно средств"));
                }
                
                // Обновляем баланс в базе данных
                databaseService.updateBalance(cardNumber, newBalance);
                
                // Создаем запись о транзакции
                databaseService.createTransaction(cardNumber, "WITHDRAWAL", amount, 
                    "Снятие наличных", newBalance);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "amount", amount,
                    "newBalance", newBalance,
                    "message", "Средства успешно сняты"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Карта не найдена"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Пополнение счета
    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> request) {
        try {
            String cardNumber = (String) request.get("cardNumber");
            Double amount = Double.valueOf(request.get("amount").toString());
            
            Optional<User> userOpt = databaseService.getUserByCardNumber(cardNumber);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                double newBalance = user.getBalance() + amount;
                
                // Обновляем баланс в базе данных
                databaseService.updateBalance(cardNumber, newBalance);
                
                // Создаем запись о транзакции
                databaseService.createTransaction(cardNumber, "DEPOSIT", amount, 
                    "Пополнение счета", newBalance);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "amount", amount,
                    "newBalance", newBalance,
                    "message", "Счет успешно пополнен"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Карта не найдена"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Перевод
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> request) {
        try {
            String fromCard = (String) request.get("fromCard");
            String toCard = (String) request.get("toCard");
            Double amount = Double.valueOf(request.get("amount").toString());
            
            Optional<User> fromUserOpt = databaseService.getUserByCardNumber(fromCard);
            if (fromUserOpt.isPresent()) {
                User fromUser = fromUserOpt.get();
                double newBalance = fromUser.getBalance() - amount;
                if (newBalance < 0) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Недостаточно средств"));
                }
                
                // Обновляем баланс отправителя
                databaseService.updateBalance(fromCard, newBalance);
                
                // Обновляем баланс получателя
                Optional<User> toUserOpt = databaseService.getUserByCardNumber(toCard);
                if (toUserOpt.isPresent()) {
                    User toUser = toUserOpt.get();
                    databaseService.updateBalance(toCard, toUser.getBalance() + amount);
                }
                
                // Создаем транзакцию перевода
                databaseService.createTransferTransaction(fromCard, toCard, amount, 
                    "Перевод на карту " + toCard, newBalance);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "amount", amount,
                    "newBalance", newBalance,
                    "message", "Перевод выполнен успешно"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Карта отправителя не найдена"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Регистрация новой карты
    @PostMapping("/register")
    public ResponseEntity<?> registerCard(@RequestBody Map<String, Object> request) {
        try {
            String fullName = (String) request.get("fullName");
            String phone = (String) request.get("phone");
            String accountType = (String) request.get("accountType");
            Double initialBalance = Double.valueOf(request.get("initialBalance").toString());
            
            // Проверяем, не существует ли уже такой телефон
            if (databaseService.phoneExists(phone)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Пользователь с таким телефоном уже существует"));
            }
            
            // Генерируем уникальные данные
            String newCardNumber;
            do {
                newCardNumber = "0001" + (System.currentTimeMillis() % 1000000000);
            } while (databaseService.cardExists(newCardNumber));
            
            String newAccountNumber = "40817810" + newCardNumber;
            String pin = "1234";
            
            // Создаем пользователя в базе данных
            User newUser = databaseService.createUser(fullName, phone, accountType, 
                newCardNumber, newAccountNumber, pin, initialBalance);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "cardNumber", newCardNumber,
                "accountNumber", newAccountNumber,
                "pin", pin,
                "balance", initialBalance,
                "fullName", fullName,
                "message", "Карта успешно создана"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Получение товаров
    @GetMapping("/products")
    public ResponseEntity<?> getProducts() {
        try {
            List<Map<String, Object>> products = Arrays.asList(
                Map.of("id", 1, "name", "Пачка сигарет", "price", 150),
                Map.of("id", 2, "name", "Кофе", "price", 80),
                Map.of("id", 3, "name", "Сэндвич", "price", 200),
                Map.of("id", 4, "name", "Вода", "price", 50),
                Map.of("id", 5, "name", "Шоколад", "price", 120),
                Map.of("id", 6, "name", "Чипсы", "price", 90)
            );
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Покупка товара
    @PostMapping("/purchase")
    public ResponseEntity<?> purchaseProduct(@RequestBody Map<String, Object> request) {
        try {
            String cardNumber = (String) request.get("cardNumber");
            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());
            
            Optional<User> userOpt = databaseService.getUserByCardNumber(cardNumber);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Демо логика покупки
                Map<Integer, Integer> productPrices = Map.of(
                    1, 150, 2, 80, 3, 200, 4, 50, 5, 120, 6, 90
                );
                
                int price = productPrices.getOrDefault(productId.intValue(), 0);
                int totalCost = price * quantity;
                double newBalance = user.getBalance() - totalCost;
                
                if (newBalance < 0) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Недостаточно средств"));
                }
                
                // Обновляем баланс в базе данных
                databaseService.updateBalance(cardNumber, newBalance);
                
                // Создаем запись о транзакции
                databaseService.createTransaction(cardNumber, "PURCHASE", (double) totalCost, 
                    "Покупка товара ID: " + productId, newBalance);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "productId", productId,
                    "quantity", quantity,
                    "totalCost", totalCost,
                    "newBalance", newBalance,
                    "message", "Покупка выполнена успешно"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Карта не найдена"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
