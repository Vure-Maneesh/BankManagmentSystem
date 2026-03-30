package com.BankManagmentSystem.repository;

import com.BankManagmentSystem.model.User;
import com.BankManagmentSystem.model.KycStatus;
import com.BankManagmentSystem.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<User, Long> {

    // ✅ No @Query needed (Spring generates automatically)

    int countByRole(Role role);

    int countByRoleAndStatus(Role role, KycStatus status);
}