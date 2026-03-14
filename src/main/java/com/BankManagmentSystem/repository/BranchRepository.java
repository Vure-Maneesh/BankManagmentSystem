package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Bank;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.User;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    // all branches of a bank
    List<Branch> findByBank(Bank bank);

    // duplicate branch validation
    boolean existsByNameAndBank(String name, Bank bank);

    // branches by city
    List<Branch> findByCity(String city);

    // manager assignment check
    boolean existsByManager(User manager);

    Optional<Branch> findByManager(User manager);

}
