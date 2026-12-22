
package com.banking.controller;
import com.banking.dto.AmountRequest;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.banking.dto.AccountRequest;
import com.banking.entity.Account;
import com.banking.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create Account
    @PostMapping
    public Account createAccount(@RequestBody AccountRequest request) {

        return accountService.createAccount(
                request.getCustomerId(),
                request.getAccountType()
        );
    }

    // Get All Accounts
    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // Get Account By Number
    @GetMapping("/{accountNumber}")
    public Account getAccountByNumber(
            @PathVariable String accountNumber) {

        return accountService.getAccountByNumber(accountNumber);
    }

    // Deposit Money
    @PostMapping("/{accountNumber}/deposit")
    public Account deposit(
            @PathVariable String accountNumber,
            @RequestBody AmountRequest request) {

        return accountService.deposit(
                accountNumber,
                request.getAmount()
        );
    }

    // Withdraw Money
    @PostMapping("/{accountNumber}/withdraw")
    public Account withdraw(
            @PathVariable String accountNumber,
            @RequestBody AmountRequest request) {

        return accountService.withdraw(
                accountNumber,
                request.getAmount()
        );
    }

}
