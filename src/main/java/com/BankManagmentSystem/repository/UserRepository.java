package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.Role;
import com.BankManagmentSystem.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByMobile(String mobile);

    boolean existsByRole(Role role);

    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);

    List<User> findByRole(Role role);

    List<User> findByBranch(Branch branch);

    long countByRole(Role role);

    long countByBranch(Branch branch);

    Optional<User> findByEmailAndRole(String email, Role role);

    long countByRoleAndBranch(Role role, Branch branch);

    boolean existsByBranchAndRole(Branch branch, Role role);

}