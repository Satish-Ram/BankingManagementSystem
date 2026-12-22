
package com.banking.service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.banking.entity.Account;
import com.banking.entity.Customer;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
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
                    new RuntimeException("Account not found"));
    }

    // Deposit Money
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getAccountByNumber(accountNumber);

        BigDecimal newBalance = account.getBalance().add(amount);

        account.setBalance(newBalance);

        return accountRepository.save(account);
    }

    // Withdraw Money
    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getAccountByNumber(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance!");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);

        account.setBalance(newBalance);

        return accountRepository.save(account);
    }

    // Validate Amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero!");
        }
    }

}
