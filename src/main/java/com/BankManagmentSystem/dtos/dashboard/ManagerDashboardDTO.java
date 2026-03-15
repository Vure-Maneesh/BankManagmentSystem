package com.BankManagmentSystem.dtos.dashboard;

import lombok.Data;

@Data
public class ManagerDashboardDTO {

    private Long pendingAccounts;

    private Long activeAccounts;

    private Long totalCustomers;

    private Long totalTransactions;

    private String branchName;
}