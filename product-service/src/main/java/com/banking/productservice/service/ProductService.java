package com.banking.productservice.service;

import com.banking.productservice.dto.ProductResponse;
import com.banking.productservice.dto.PurchaseRequest;
import com.banking.productservice.entity.Product;
import com.banking.productservice.entity.Purchase;
import com.banking.productservice.repository.ProductRepository;
import com.banking.productservice.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private PurchaseRepository purchaseRepository;
    
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getAvailableProducts() {
        return productRepository.findAvailableProductsOrdered()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByCategory(category)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public Optional<ProductResponse> getProductById(Long id) {
        return productRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    public ProductResponse createProduct(Product product) {
        Product savedProduct = productRepository.save(product);
        return convertToResponse(savedProduct);
    }
    
    public ProductResponse updateProduct(Long id, Product product) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Продукт не найден"));
        
        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setIsAvailable(product.getIsAvailable());
        
        Product updatedProduct = productRepository.save(existingProduct);
        return convertToResponse(updatedProduct);
    }
    
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Продукт не найден");
        }
        productRepository.deleteById(id);
    }
    
    public Purchase createPurchase(PurchaseRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Продукт не найден"));
        
        if (!product.getIsAvailable()) {
            throw new RuntimeException("Продукт недоступен для покупки");
        }
        
        BigDecimal totalPrice = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
        
        Purchase purchase = new Purchase();
        purchase.setTransactionId(request.getTransactionId());
        purchase.setProductId(request.getProductId());
        purchase.setQuantity(request.getQuantity());
        purchase.setUnitPrice(product.getPrice());
        purchase.setTotalPrice(totalPrice);
        
        return purchaseRepository.save(purchase);
    }
    
    public List<Purchase> getPurchasesByTransactionId(Long transactionId) {
        return purchaseRepository.findByTransactionId(transactionId);
    }
    
    private ProductResponse convertToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setPrice(product.getPrice());
        response.setCategory(product.getCategory());
        response.setDescription(product.getDescription());
        response.setIsAvailable(product.getIsAvailable());
        response.setCreatedAt(product.getCreatedAt());
        return response;
    }
}
