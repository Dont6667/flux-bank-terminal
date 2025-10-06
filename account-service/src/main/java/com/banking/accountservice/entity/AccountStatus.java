package com.banking.accountservice.entity;

public enum AccountStatus {
    ACTIVE("Активный"),
    BLOCKED("Заблокирован"),
    CLOSED("Закрыт");
    
    private final String description;
    
    AccountStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}