package com.banking.productservice.repository;

import com.banking.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByCategory(String category);
    
    List<Product> findByIsAvailable(Boolean isAvailable);
    
    @Query("SELECT p FROM Product p WHERE p.isAvailable = true ORDER BY p.category, p.name")
    List<Product> findAvailableProductsOrdered();
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.isAvailable = true")
    List<Product> findByNameContainingAndAvailable(@Param("name") String name);
}
