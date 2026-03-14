package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Beneficiary;
import com.BankManagmentSystem.model.User;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findByCustomer(User customer);

    Optional<Beneficiary> findByAccountNumberAndCustomer(
            String accountNumber,
            User customer);

    boolean existsByAccountNumberAndCustomer(
            String accountNumber,
            User customer);
}