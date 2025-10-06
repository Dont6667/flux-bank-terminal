package com.banking.productservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PurchaseRequest {
    
    @NotNull(message = "ID продукта обязателен")
    private Long productId;
    
    @NotNull(message = "Количество обязательно")
    @DecimalMin(value = "1", message = "Количество должно быть больше 0")
    private Integer quantity = 1;
    
    @NotNull(message = "ID транзакции обязателен")
    private Long transactionId;
    
    // Constructors
    public PurchaseRequest() {}
    
    public PurchaseRequest(Long productId, Integer quantity, Long transactionId) {
        this.productId = productId;
        this.quantity = quantity;
        this.transactionId = transactionId;
    }
    
    // Getters and Setters
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public Long getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }
}
