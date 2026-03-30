package com.BankManagmentSystem.interfaces;

import java.util.List;

import com.BankManagmentSystem.dtos.account.AccountApprovalResponseDTO;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;
import com.BankManagmentSystem.dtos.dashboard.managerDashboard.ManagerDashboardResponseDTO;
import com.BankManagmentSystem.exceptions.AccountException;
import com.BankManagmentSystem.exceptions.ManagerNotFound;

public interface ManagerService {

    // ✅ DASHBOARD
    ManagerDashboardResponseDTO getFullDashboard();

    // Accounts
    AccountApprovalResponseDTO approveAccount(Long accountId)
            throws ManagerNotFound, AccountException;

    void rejectAccount(Long accountId);

    List<AccountResponseDTO> getallPendingAccounts();

    List<AccountResponseDTO> getAllAccountsByBranch();
}