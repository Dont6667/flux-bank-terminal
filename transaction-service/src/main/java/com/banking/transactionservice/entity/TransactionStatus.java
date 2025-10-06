package com.banking.transactionservice.entity;

public enum TransactionStatus {
    PENDING("В обработке"),
    COMPLETED("Завершена"),
    FAILED("Неудачная"),
    CANCELLED("Отменена");
    
    private final String description;
    
    TransactionStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
