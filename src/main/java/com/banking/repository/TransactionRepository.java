
package com.banking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.banking.entity.BankTransaction;

public interface TransactionRepository
        extends JpaRepository<BankTransaction, Long> {

    List<BankTransaction>
    findByAccount_AccountNumberOrderByTransactionDateDesc(
            String accountNumber);

}
