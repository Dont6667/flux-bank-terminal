package com.banking.transactionservice.controller;

import com.banking.transactionservice.dto.TransactionRequest;
import com.banking.transactionservice.dto.TransactionResponse;
import com.banking.transactionservice.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@RequestBody TransactionRequest request) {
        try {
            TransactionResponse transaction = transactionService.createTransaction(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
        Optional<TransactionResponse> transaction = transactionService.getTransactionById(id);
        return transaction.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/transaction-id/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransactionByTransactionId(@PathVariable String transactionId) {
        Optional<TransactionResponse> transaction = transactionService.getTransactionByTransactionId(transactionId);
        return transaction.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByAccountId(@PathVariable Long accountId) {
        List<TransactionResponse> transactions = transactionService.getTransactionsByAccountId(accountId);
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        List<TransactionResponse> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }
    
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@RequestParam Long accountId, 
                                                      @RequestParam BigDecimal amount,
                                                      @RequestParam(required = false) String description) {
        try {
            String desc = description != null ? description : "Пополнение счета";
            TransactionResponse transaction = transactionService.processDeposit(accountId, amount, desc);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@RequestParam Long accountId, 
                                                      @RequestParam BigDecimal amount,
                                                      @RequestParam(required = false) String description) {
        try {
            String desc = description != null ? description : "Снятие наличных";
            TransactionResponse transaction = transactionService.processWithdrawal(accountId, amount, desc);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@RequestParam Long fromAccountId, 
                                                       @RequestParam Long toAccountId,
                                                       @RequestParam BigDecimal amount,
                                                       @RequestParam(required = false) String description) {
        try {
            String desc = description != null ? description : "Перевод между счетами";
            TransactionResponse transaction = transactionService.processTransfer(fromAccountId, toAccountId, amount, desc);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/purchase")
    public ResponseEntity<TransactionResponse> purchase(@RequestParam Long accountId, 
                                                       @RequestParam BigDecimal amount,
                                                       @RequestParam(required = false) String description) {
        try {
            String desc = description != null ? description : "Покупка товара";
            TransactionResponse transaction = transactionService.processPurchase(accountId, amount, desc);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TransactionResponse> cancelTransaction(@PathVariable Long id) {
        try {
            TransactionResponse transaction = transactionService.cancelTransaction(id);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
