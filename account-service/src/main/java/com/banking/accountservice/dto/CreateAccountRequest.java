package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public class CreateAccountRequest {
    
    @NotBlank(message = "Номер счета обязателен")
    private String accountNumber;
    
    @NotBlank(message = "ID клиента обязателен")
    private String customerId;
    
    @NotBlank(message = "Имя клиента обязательно")
    private String customerName;
    
    @NotNull(message = "Тип счета обязателен")
    private AccountType accountType;
    
    @PositiveOrZero(message = "Начальный баланс не может быть отрицательным")
    private BigDecimal initialBalance = BigDecimal.ZERO;
    
    @PositiveOrZero(message = "Кредитный лимит не может быть отрицательным")
    private BigDecimal creditLimit = BigDecimal.ZERO;
    
    // Constructors
    public CreateAccountRequest() {}
    
    public CreateAccountRequest(String accountNumber, String customerId, String customerName, 
                               AccountType accountType, BigDecimal initialBalance) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.accountType = accountType;
        this.initialBalance = initialBalance;
    }
    
    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public AccountType getAccountType() {
        return accountType;
    }
    
    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
    
    public BigDecimal getInitialBalance() {
        return initialBalance;
    }
    
    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
    
    public BigDecimal getCreditLimit() {
        return creditLimit;
    }
    
    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }
}
