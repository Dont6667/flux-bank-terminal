package com.banking.terminal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String cardNumber;
    
    @Column(nullable = false)
    private String transactionType;
    
    @Column(nullable = false)
    private Double amount;
    
    @Column
    private String description;
    
    @Column
    private String toCardNumber;
    
    @Column(nullable = false)
    private Double balanceAfter;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    // Конструкторы
    public Transaction() {}
    
    public Transaction(String cardNumber, String transactionType, Double amount, 
                     String description, Double balanceAfter) {
        this.cardNumber = cardNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.balanceAfter = balanceAfter;
        this.createdAt = LocalDateTime.now();
    }
    
    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getToCardNumber() { return toCardNumber; }
    public void setToCardNumber(String toCardNumber) { this.toCardNumber = toCardNumber; }
    
    public Double getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(Double balanceAfter) { this.balanceAfter = balanceAfter; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
