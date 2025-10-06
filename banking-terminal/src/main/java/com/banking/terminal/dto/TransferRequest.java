package com.banking.terminal.dto;

import java.math.BigDecimal;

public class TransferRequest {
    private String fromCardNumber;
    private String toAccountNumber;
    private BigDecimal amount;

    public TransferRequest() {}

    public TransferRequest(String fromCardNumber, String toAccountNumber, BigDecimal amount) {
        this.fromCardNumber = fromCardNumber;
        this.toAccountNumber = toAccountNumber;
        this.amount = amount;
    }

    public String getFromCardNumber() {
        return fromCardNumber;
    }

    public void setFromCardNumber(String fromCardNumber) {
        this.fromCardNumber = fromCardNumber;
    }

    public String getToAccountNumber() {
        return toAccountNumber;
    }

    public void setToAccountNumber(String toAccountNumber) {
        this.toAccountNumber = toAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
