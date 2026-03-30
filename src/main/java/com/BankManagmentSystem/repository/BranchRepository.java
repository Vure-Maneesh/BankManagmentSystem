package com.BankManagmentSystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto;
import com.BankManagmentSystem.model.Bank;
import com.BankManagmentSystem.model.Branch;
import com.BankManagmentSystem.model.User;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    // ================= BANK =================

    // all branches of a bank
    List<Branch> findByBank(Bank bank);

    // ================= VALIDATION =================

    // duplicate branch validation
    boolean existsByNameAndBank(String name, Bank bank);

    // ================= LOCATION =================

    // branches by city
    List<Branch> findByCity(String city);

    // ================= MANAGER =================

    // check if manager already assigned to branch
    boolean existsByManager(User manager);

    // get branch by manager
    Optional<Branch> findByManager(User manager);

    // ================= EXTRA USEFUL =================

    // count branches in bank (dashboard)
    long countByBank(Bank bank);

    @Query("""
                SELECT new com.BankManagmentSystem.dtos.dashboard.adminDashboard.ChartDataDto(
                    b.name,
                    COUNT(m)
                )
                FROM Branch b
                LEFT JOIN b.manager m
                GROUP BY b.name
            """)
    List<ChartDataDto> getManagersPerBranch();

}