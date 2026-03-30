package com.BankManagmentSystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.dashboard.managerDashboard.*;
import com.BankManagmentSystem.model.*;
import com.BankManagmentSystem.repository.*;

@Service
@RequiredArgsConstructor
public class ManagerDashboardServiceImpl {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    // 🔥 MAIN METHOD
    public ManagerDashboardResponseDTO getFullDashboard(User manager) {

        ManagerDashboardResponseDTO response = new ManagerDashboardResponseDTO();

        Long branchId = manager.getBranch().getId();

        // ✅ STATS
        ManagerDashboardStatsDTO stats = new ManagerDashboardStatsDTO();

        stats.setPendingAccounts(
                (int) accountRepository.countByBranch_IdAndStatus(branchId, AccountStatus.PENDING));

        stats.setActiveAccounts(
                (int) accountRepository.countByBranch_IdAndStatus(branchId, AccountStatus.ACTIVE));

        stats.setTotalCustomers(
                (int) userRepository.countByBranch(manager.getBranch()));

        stats.setTotalTransactions(
                (int) transactionRepository.count());

        stats.setBranchName(manager.getBranch().getName());

        response.setStats(stats);

        // ✅ CHARTS
        response.setAccountsPerMonth(
                accountRepository.getAccountsPerMonth(branchId));

        response.setAccountTypeDistribution(
                accountRepository.getAccountTypeDistribution(branchId));

        return response;
    }
}