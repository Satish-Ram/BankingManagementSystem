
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
import com.banking.entity.AccountStatus;
import com.banking.entity.Customer;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;
import com.banking.exception.ResourceNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    
    private static final Logger log =
            LoggerFactory.getLogger(AccountService.class);
    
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
        
        checkAccountActive(account);

        account.setBalance(account.getBalance().add(amount));

        accountRepository.save(account);

        saveTransaction(account, amount, TransactionType.DEPOSIT);
        
        log.info("Deposit operation started");

     
        log.info("Deposit completed successfully");

        return account;
    }

    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getAccountByNumber(accountNumber);
        
        checkAccountActive(account);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance!");
        }

        account.setBalance(account.getBalance().subtract(amount));

        accountRepository.save(account);

        saveTransaction(account, amount, TransactionType.WITHDRAWAL);
        
        log.info("Withdrawal operation started");

        log.info("Withdrawal completed successfully");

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
    
    @Transactional
    public String transferMoney(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Transfer amount must be greater than zero"
            );
        }

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException(
                "Source and destination accounts must be different"
            );
        }

        // Lock accounts in consistent order to reduce deadlock risk
        String firstNumber = fromAccountNumber.compareTo(toAccountNumber) < 0
                ? fromAccountNumber : toAccountNumber;

        String secondNumber = fromAccountNumber.compareTo(toAccountNumber) < 0
                ? toAccountNumber : fromAccountNumber;

        Account firstAccount = accountRepository
                .findByAccountNumberForUpdate(firstNumber)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found: " + firstNumber));

        Account secondAccount = accountRepository
                .findByAccountNumberForUpdate(secondNumber)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found: " + secondNumber));

        Account fromAccount = fromAccountNumber.equals(firstNumber)
                ? firstAccount : secondAccount;

        Account toAccount = toAccountNumber.equals(firstNumber)
                ? firstAccount : secondAccount;

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                "Insufficient balance for transfer"
            );
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        checkAccountActive(fromAccount);
        checkAccountActive(toAccount);

        saveTransaction(fromAccount, amount, TransactionType.TRANSFER_OUT);
        saveTransaction(toAccount, amount, TransactionType.TRANSFER_IN);
        
        log.info("Money transfer started");

        log.info("Money transfer completed successfully");
        
        return "Money transferred successfully";
    }
    
    private void checkAccountActive(Account account) {

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException(
                "Account is blocked. Transaction not allowed."
            );
        }
    }
    
    public String blockAccount(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));

        account.setStatus(AccountStatus.BLOCKED);

        accountRepository.save(account);

        return "Account blocked successfully";
    }
    
    public String unblockAccount(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));

        account.setStatus(AccountStatus.ACTIVE);

        accountRepository.save(account);

        return "Account activated successfully";
    }
    

}
