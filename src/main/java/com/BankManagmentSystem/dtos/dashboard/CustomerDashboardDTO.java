package com.BankManagmentSystem.dtos.dashboard;

import java.util.List;
import com.BankManagmentSystem.dtos.transaction.TransactionResponseDTO;

import lombok.Data;

@Data
public class CustomerDashboardDTO {

    private String accountNumber;

    private String accountType;

    private Double balance;

    private Double totalDeposits;

    private Double totalWithdrawals;

    private List<TransactionResponseDTO> recentTransactions;
}