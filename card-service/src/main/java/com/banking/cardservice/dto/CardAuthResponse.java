package com.banking.cardservice.dto;

import java.time.LocalDateTime;

public class CardAuthResponse {
    
    private boolean success;
    private String message;
    private String token;
    private Long accountId;
    private String accountNumber;
    private LocalDateTime timestamp;
    
    // Constructors
    public CardAuthResponse() {}
    
    public CardAuthResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
    
    public CardAuthResponse(boolean success, String message, String token, Long accountId, String accountNumber) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Long getAccountId() {
        return accountId;
    }
    
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
