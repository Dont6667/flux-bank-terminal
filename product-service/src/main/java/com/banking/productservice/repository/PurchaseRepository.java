package com.banking.productservice.repository;

import com.banking.productservice.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    
    List<Purchase> findByTransactionId(Long transactionId);
    
    List<Purchase> findByProductId(Long productId);
    
    @Query("SELECT p FROM Purchase p WHERE p.transactionId = :transactionId")
    List<Purchase> findByTransactionIdOrdered(@Param("transactionId") Long transactionId);
}
