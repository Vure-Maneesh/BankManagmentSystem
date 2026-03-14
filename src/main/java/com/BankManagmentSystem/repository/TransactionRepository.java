package com.BankManagmentSystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.Transaction;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccount(Account account);

    List<Transaction> findByAccountOrderByCreatedAtDesc(Account account);

    List<Transaction> findTop10ByAccountOrderByCreatedAtDesc(Account account);
}