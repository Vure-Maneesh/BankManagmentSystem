package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Account;
import com.BankManagmentSystem.model.AccountStatus;
import com.BankManagmentSystem.model.AccountType;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.User;

public interface AccountRepository extends JpaRepository<Account, Long> {

        // ================= BASIC =================

        Optional<Account> findByAccountNumber(String accountNumber);

        boolean existsByAccountNumber(String accountNumber);

        Optional<Account> findTopByOrderByIdDesc();

        Optional<Account> findTopByCustomerOrderByIdDesc(User customer);

        // ================= CUSTOMER =================

        List<Account> findByCustomer(User customer);

        List<Account> findByCustomer_Email(String email);

        List<Account> findByCustomerAndStatus(User customer, AccountStatus status);

        boolean existsByCustomerAndAccountType(User customer, AccountType accountType);

        boolean existsByCustomerAndAccountTypeAndStatus(
                        User customer,
                        AccountType accountType,
                        AccountStatus status);

        // ================= BRANCH =================

        List<Account> findByBranch(Branch branch);

        List<Account> findByBranch_BranchId(Long branchId);

        List<Account> findByBranch_BranchIdAndStatus(
                        Long branchId,
                        AccountStatus status);

        // ================= MANAGER APPROVAL =================

        List<Account> findByStatus(AccountStatus status);

        List<Account> findByBranchAndStatus(
                        Branch branch,
                        AccountStatus status);

        // ================= DASHBOARD =================

        long countByBranch_BranchId(Long branchId);

        long countByBranch_BranchIdAndStatus(
                        Long branchId,
                        AccountStatus status);

        long countByCustomer(User customer);

        long countByStatus(AccountStatus status);

}