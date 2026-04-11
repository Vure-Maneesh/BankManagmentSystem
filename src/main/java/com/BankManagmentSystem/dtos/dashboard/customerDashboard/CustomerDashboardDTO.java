package com.BankManagmentSystem.dtos.dashboard.customerDashboard;

import java.util.List;

import com.BankManagmentSystem.dtos.BankAccountDTO;
import com.BankManagmentSystem.dtos.transaction.TransactionResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDashboardDTO {

    private List<BankAccountDTO> accounts; // ✅ multiple accounts

    private Double totalDeposits;
    private Double totalWithdrawals;

    private List<TransactionResponseDTO> recentTransactions;

    private List<SpendingDTO> spendingAnalytics;
}