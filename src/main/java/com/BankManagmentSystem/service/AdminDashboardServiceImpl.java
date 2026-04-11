package com.BankManagmentSystem.service;

import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.dashboard.adminDashboard.AdminDashboardDTO;
import com.BankManagmentSystem.dtos.dashboard.adminDashboard.AdminDashboardResponseDTO;
import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;
import com.BankManagmentSystem.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl {

    private final AdminRepository adminRepository;
    private final BankRepository bankRepository;
    private final BranchRepository branchRepository;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    // ✅ STATS
    public AdminDashboardDTO getDashboardStats() {

        AdminDashboardDTO dto = new AdminDashboardDTO();

        dto.setTotalBanks((int) bankRepository.count());
        dto.setTotalBranches((int) branchRepository.count());

        dto.setTotalManagers(adminRepository.countByRole(Role.MANAGER));
        dto.setTotalCustomers(adminRepository.countByRole(Role.CUSTOMER));

        dto.setPendingManagers(
                adminRepository.countByRoleAndStatus(Role.MANAGER, KycStatus.PENDING));

        dto.setTotalTransactions((int) transactionRepository.count());

        return dto;
    }

    // ✅ FULL DASHBOARD (SINGLE API)
    public AdminDashboardResponseDTO getFullDashboard() {

        AdminDashboardResponseDTO response = new AdminDashboardResponseDTO();

        response.setStats(getDashboardStats());
        response.setTransactionsPerBranch(
                transactionRepository.getTransactionsPerBranch());

        response.setAccountsPerBranch(accountRepository.getAccountsPerBranch());

        return response;
    }
}