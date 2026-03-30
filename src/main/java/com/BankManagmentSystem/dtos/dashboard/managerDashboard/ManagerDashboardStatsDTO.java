package com.BankManagmentSystem.dtos.dashboard.managerDashboard;

import lombok.Data;

@Data
public class ManagerDashboardStatsDTO {

    private int pendingAccounts;
    private int activeAccounts;
    private int totalCustomers;
    private int totalTransactions;
    private String branchName;
}