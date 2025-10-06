package com.banking.cardservice.dto;

import com.banking.cardservice.entity.CardStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class CreateCardRequest {
    
    @NotBlank(message = "Номер карты обязателен")
    @Pattern(regexp = "\\d{16}", message = "Номер карты должен содержать 16 цифр")
    private String cardNumber;
    
    @NotNull(message = "ID счета обязателен")
    private Long accountId;
    
    @NotBlank(message = "Имя держателя карты обязательно")
    private String cardHolderName;
    
    @NotBlank(message = "PIN код обязателен")
    @Pattern(regexp = "\\d{4}", message = "PIN код должен содержать 4 цифры")
    private String pin;
    
    @NotNull(message = "Дата истечения обязательна")
    private LocalDate expiryDate;
    
    private CardStatus status = CardStatus.ACTIVE;
    
    // Constructors
    public CreateCardRequest() {}
    
    public CreateCardRequest(String cardNumber, Long accountId, String cardHolderName, 
                            String pin, LocalDate expiryDate) {
        this.cardNumber = cardNumber;
        this.accountId = accountId;
        this.cardHolderName = cardHolderName;
        this.pin = pin;
        this.expiryDate = expiryDate;
    }
    
    // Getters and Setters
    public String getCardNumber() {
        return cardNumber;
    }
    
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    public Long getAccountId() {
        return accountId;
    }
    
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
    
    public String getCardHolderName() {
        return cardHolderName;
    }
    
    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }
    
    public String getPin() {
        return pin;
    }
    
    public void setPin(String pin) {
        this.pin = pin;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public CardStatus getStatus() {
        return status;
    }
    
    public void setStatus(CardStatus status) {
        this.status = status;
    }
}
