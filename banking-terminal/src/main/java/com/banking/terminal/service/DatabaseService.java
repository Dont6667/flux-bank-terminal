package com.banking.terminal.service;

import com.banking.terminal.entity.Transaction;
import com.banking.terminal.entity.User;
import com.banking.terminal.repository.TransactionRepository;
import com.banking.terminal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DatabaseService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public DatabaseService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // Аутентификация пользователя
    public Optional<User> authenticateUser(String cardNumber, String pin) {
        return userRepository.findByCardNumber(cardNumber)
                .filter(user -> user.getPin().equals(pin) && user.getIsActive());
    }

    // Получение пользователя по номеру карты
    public Optional<User> getUserByCardNumber(String cardNumber) {
        return userRepository.findByCardNumber(cardNumber);
    }

    // Создание нового пользователя
    public User createUser(String fullName, String phone, String accountType, 
                          String cardNumber, String accountNumber, String pin, Double balance) {
        User user = new User(fullName, phone, accountType, cardNumber, accountNumber, pin, balance);
        return userRepository.save(user);
    }

    // Обновление баланса пользователя
    public User updateBalance(String cardNumber, Double newBalance) {
        Optional<User> userOpt = userRepository.findByCardNumber(cardNumber);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setBalance(newBalance);
            return userRepository.save(user);
        }
        throw new RuntimeException("Пользователь не найден");
    }

    // Создание транзакции
    public Transaction createTransaction(String cardNumber, String transactionType, 
                                      Double amount, String description, Double balanceAfter) {
        Transaction transaction = new Transaction(cardNumber, transactionType, amount, description, balanceAfter);
        return transactionRepository.save(transaction);
    }

    // Создание транзакции перевода
    public Transaction createTransferTransaction(String fromCard, String toCard, 
                                              Double amount, String description, Double balanceAfter) {
        Transaction transaction = new Transaction(fromCard, "TRANSFER", amount, description, balanceAfter);
        transaction.setToCardNumber(toCard);
        return transactionRepository.save(transaction);
    }

    // Получение истории транзакций
    public List<Transaction> getTransactionHistory(String cardNumber) {
        return transactionRepository.findByCardNumberOrderByCreatedAtDesc(cardNumber);
    }

    // Проверка существования карты
    public boolean cardExists(String cardNumber) {
        return userRepository.existsByCardNumber(cardNumber);
    }

    // Проверка существования телефона
    public boolean phoneExists(String phone) {
        return userRepository.existsByPhone(phone);
    }

    // Получение всех пользователей (для админ-панели)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
