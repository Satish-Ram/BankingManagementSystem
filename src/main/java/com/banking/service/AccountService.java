
package com.banking.service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import com.banking.entity.BankTransaction;
import com.banking.entity.TransactionType;
import com.banking.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.banking.entity.Account;
import com.banking.entity.Customer;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;
import com.banking.exception.ResourceNotFoundException;
import com.banking.exception.InsufficientBalanceException;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    
    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }
    

    private void saveTransaction(
            Account account,
            BigDecimal amount,
            TransactionType type) {

        BankTransaction transaction = new BankTransaction();

        transaction.setTransactionReference(
            "TXN" + java.util.UUID.randomUUID()
                .toString().replace("-", "")
                .substring(0, 12).toUpperCase()
        );

        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setAccount(account);

        transactionRepository.save(transaction);
    }

    // Create Bank Account
    public Account createAccount(Long customerId, String accountType) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                    new RuntimeException("Customer not found"));

        Account account = new Account();

        // Generate unique account number
        String accountNumber =
                "ACC" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 12).toUpperCase();

        account.setAccountNumber(accountNumber);
        account.setAccountType(accountType);
        account.setBalance(BigDecimal.ZERO);
        account.setCustomer(customer);

        return accountRepository.save(account);
    }

    // Get All Accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Get Account By Account Number
    
    public Account getAccountByNumber(String accountNumber) {

        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));
    }
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getAccountByNumber(accountNumber);

        account.setBalance(account.getBalance().add(amount));

        accountRepository.save(account);

        saveTransaction(account, amount, TransactionType.DEPOSIT);

        return account;
    }

    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getAccountByNumber(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance!");
        }

        account.setBalance(account.getBalance().subtract(amount));

        accountRepository.save(account);

        saveTransaction(account, amount, TransactionType.WITHDRAWAL);

        return account;
    }

    // Validate Amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero!"
            );
        }
    }
    

}
