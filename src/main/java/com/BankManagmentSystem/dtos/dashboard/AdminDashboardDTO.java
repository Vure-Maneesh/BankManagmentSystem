package com.BankManagmentSystem.dtos.dashboard;

import lombok.Data;

@Data
public class AdminDashboardDTO {

    private Long totalBanks;

    private Long totalBranches;

    private Long totalManagers;

    private Long totalCustomers;

    private Long pendingManagers;

    private Long totalTransactions;
}