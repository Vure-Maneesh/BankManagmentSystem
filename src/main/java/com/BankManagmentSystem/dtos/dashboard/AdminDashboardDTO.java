package com.BankManagmentSystem.dtos.dashboard;

import lombok.*;

@Data
public class AdminDashboardDTO {

    private Long totalBranches;

    private Long totalManagers;

    private Long totalCustomers;

    private Long totalAccounts;

    private Long pendingAccounts;

    private Long activeAccounts;
}