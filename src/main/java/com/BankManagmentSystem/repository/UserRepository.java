package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto;
import com.BankManagmentSystem.model.Bank;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {

    // ================= AUTH =================

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    Optional<User> findByEmailAndRole(String email, Role role);

    // ================= VALIDATION =================

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByRole(Role role);

    // ================= ROLE =================

    List<User> findByRole(Role role);

    List<User> findByRoleAndStatus(Role role, KycStatus status);

    long countByRole(Role role);

    // ================= BRANCH =================

    List<User> findByBranch(Branch branch);

    long countByBranch_Bank(Bank bank);

    long countByBranch(Branch branch);

    long countByRoleAndBranch(Role role, Branch branch);

    boolean existsByBranchAndRole(Branch branch, Role role);

}