package com.banking.cardservice.entity;

public enum CardStatus {
    ACTIVE("Активная"),
    BLOCKED("Заблокирована"),
    EXPIRED("Истекла");
    
    private final String description;
    
    CardStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
