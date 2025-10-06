package com.banking.terminal.repository;

import com.banking.terminal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByCardNumber(String cardNumber);
    Optional<User> findByPhone(String phone);
    boolean existsByCardNumber(String cardNumber);
    boolean existsByPhone(String phone);
}
