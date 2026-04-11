package com.BankManagmentSystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.BankManagmentSystem.dtos.dashboard.managerDashboard.*;
import com.BankManagmentSystem.model.*;
import com.BankManagmentSystem.model.enums.AccountStatus;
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

                Branch branch = manager.getBranch();
                Long branchId = branch.getId();

                // ✅ STATS
                ManagerDashboardStatsDTO stats = new ManagerDashboardStatsDTO();

                // ✅ Accounts (branch-level)
                stats.setPendingAccounts(
                                (int) accountRepository.countByBranch_IdAndStatus(branchId, AccountStatus.PENDING));

                stats.setActiveAccounts(
                                (int) accountRepository.countByBranch_IdAndStatus(branchId, AccountStatus.ACTIVE));

                // ✅ Customers (ONLY THIS BRANCH)
                stats.setTotalCustomers(
                                (int) userRepository.countByBranch(branch));

                // ✅ Transactions (ONLY THIS BRANCH)
                stats.setTotalTransactions(
                                (int) transactionRepository.countByBranchId(branchId));

                stats.setBranchName(branch.getName());

                response.setStats(stats);

                // ✅ Charts (already branch-level 👍)
                response.setAccountsPerMonth(
                                accountRepository.getAccountsPerMonth(branchId));

                response.setAccountTypeDistribution(
                                accountRepository.getAccountTypeDistribution(branchId));

                return response;
        }
}