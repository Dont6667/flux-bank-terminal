package com.banking.accountservice.service;

import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import com.banking.accountservice.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    public AccountResponse createAccount(CreateAccountRequest request) {
        // Проверяем, что счет с таким номером не существует
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new RuntimeException("Счет с номером " + request.getAccountNumber() + " уже существует");
        }
        
        Account account = new Account();
        account.setAccountNumber(request.getAccountNumber());
        account.setCustomerId(request.getCustomerId());
        account.setCustomerName(request.getCustomerName());
        account.setBalance(request.getInitialBalance());
        account.setCreditLimit(request.getCreditLimit());
        account.setAccountType(request.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setIsBlocked(false);
        
        Account savedAccount = accountRepository.save(account);
        return convertToResponse(savedAccount);
    }
    
    public Optional<AccountResponse> getAccountById(Long id) {
        return accountRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    public Optional<AccountResponse> getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::convertToResponse);
    }
    
    public List<AccountResponse> getAccountsByCustomerId(String customerId) {
        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public AccountResponse updateBalance(Long accountId, BigDecimal newBalance) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);
        return convertToResponse(updatedAccount);
    }
    
    public AccountResponse blockAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        account.setStatus(AccountStatus.BLOCKED);
        account.setIsBlocked(true);
        Account updatedAccount = accountRepository.save(account);
        return convertToResponse(updatedAccount);
    }
    
    public AccountResponse unblockAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        account.setStatus(AccountStatus.ACTIVE);
        account.setIsBlocked(false);
        Account updatedAccount = accountRepository.save(account);
        return convertToResponse(updatedAccount);
    }
    
    public boolean hasSufficientFunds(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        BigDecimal availableBalance = account.getBalance().add(account.getCreditLimit());
        return availableBalance.compareTo(amount) >= 0;
    }
    
    public AccountResponse deposit(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        if (account.getIsBlocked()) {
            throw new RuntimeException("Счет заблокирован");
        }
        
        account.setBalance(account.getBalance().add(amount));
        Account updatedAccount = accountRepository.save(account);
        return convertToResponse(updatedAccount);
    }
    
    public AccountResponse withdraw(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Счет не найден"));
        
        if (account.getIsBlocked()) {
            throw new RuntimeException("Счет заблокирован");
        }
        
        if (!hasSufficientFunds(accountId, amount)) {
            throw new RuntimeException("Недостаточно средств");
        }
        
        account.setBalance(account.getBalance().subtract(amount));
        Account updatedAccount = accountRepository.save(account);
        return convertToResponse(updatedAccount);
    }
    
    private AccountResponse convertToResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setCustomerId(account.getCustomerId());
        response.setCustomerName(account.getCustomerName());
        response.setBalance(account.getBalance());
        response.setCreditLimit(account.getCreditLimit());
        response.setAccountType(account.getAccountType());
        response.setStatus(account.getStatus());
        response.setIsBlocked(account.getIsBlocked());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }
}
