
package com.banking.controller;
import com.banking.dto.AmountRequest;
import com.banking.dto.TransferRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.banking.entity.BankTransaction;
import com.banking.repository.TransactionRepository;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.banking.dto.AccountRequest;
import com.banking.entity.Account;
import com.banking.service.AccountService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransactionRepository transactionRepository;

    public AccountController(
            AccountService accountService,
            TransactionRepository transactionRepository) {

        this.accountService = accountService;
        this.transactionRepository = transactionRepository;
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

	@GetMapping("/{accountNumber}/transactions")
	public List<BankTransaction> getTransactionHistory(
	        @PathVariable String accountNumber) {
	
	    return transactionRepository
	            .findByAccount_AccountNumberOrderByTransactionDateDesc(
	                    accountNumber);
	}
	
	@PostMapping("/transfer")
	public ResponseEntity<String> transferMoney(
	        @Valid @RequestBody TransferRequest request) {

	    String response = accountService.transferMoney(
	            request.getFromAccountNumber(),
	            request.getToAccountNumber(),
	            request.getAmount()
	    );

	    return ResponseEntity.ok(response);
	}
	
	@PutMapping("/{accountNumber}/block")
	public ResponseEntity<String> blockAccount(
	        @PathVariable String accountNumber) {

	    return ResponseEntity.ok(
	        accountService.blockAccount(accountNumber)
	    );
	}
	
	@PutMapping("/{accountNumber}/unblock")
	public ResponseEntity<String> unblockAccount(
	        @PathVariable String accountNumber) {

	    return ResponseEntity.ok(
	        accountService.unblockAccount(accountNumber)
	    );
	}


}
