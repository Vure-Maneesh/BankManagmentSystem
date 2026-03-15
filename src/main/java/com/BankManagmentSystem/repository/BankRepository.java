package com.BankManagmentSystem.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Bank;

public interface BankRepository extends JpaRepository<Bank, Long> {

    Optional<Bank> findFirstByOrderByBankIdAsc();

}