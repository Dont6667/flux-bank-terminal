package com.banking.accountservice.entity;

public enum AccountType {
    CHECKING("Расчетный счет"),
    SAVINGS("Сберегательный счет"),
    CREDIT("Кредитный счет");
    
    private final String description;
    
    AccountType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}