package com.banking.accountservice.repository;

import com.banking.accountservice.entity.Card;
import com.banking.accountservice.entity.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    Optional<Card> findByCardNumber(String cardNumber);
    
    List<Card> findByAccountId(Long accountId);
    
    List<Card> findByStatus(CardStatus status);
    
    List<Card> findByIsBlocked(Boolean isBlocked);
    
    @Query("SELECT c FROM Card c WHERE c.account.id = :accountId AND c.status = :status")
    List<Card> findByAccountIdAndStatus(@Param("accountId") Long accountId, 
                                        @Param("status") CardStatus status);
    
    @Query("SELECT c FROM Card c WHERE c.cardNumber = :cardNumber AND c.status = 'ACTIVE' AND c.isBlocked = false")
    Optional<Card> findActiveCardByNumber(@Param("cardNumber") String cardNumber);
    
    boolean existsByCardNumber(String cardNumber);
}
