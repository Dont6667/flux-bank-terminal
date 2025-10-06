package com.banking.terminal.dto;

import java.math.BigDecimal;

public class CreateAccountRequest {

    private String accountNumber;
    private String customerId;
    private String customerName;
    // Используем строковое представление типа счета: CHECKING | SAVINGS | CREDIT
    private String accountType;
    private BigDecimal initialBalance = BigDecimal.ZERO;
    private BigDecimal creditLimit = BigDecimal.ZERO;

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }

    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
}


