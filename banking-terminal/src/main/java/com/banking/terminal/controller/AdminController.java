package com.banking.terminal.controller;

import com.banking.terminal.entity.User;
import com.banking.terminal.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final DatabaseService databaseService;

    @Autowired
    public AdminController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    // Получение всех пользователей
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = databaseService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Получение истории транзакций пользователя
    @GetMapping("/transactions/{cardNumber}")
    public ResponseEntity<?> getUserTransactions(@PathVariable String cardNumber) {
        try {
            List<com.banking.terminal.entity.Transaction> transactions = 
                databaseService.getTransactionHistory(cardNumber);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
