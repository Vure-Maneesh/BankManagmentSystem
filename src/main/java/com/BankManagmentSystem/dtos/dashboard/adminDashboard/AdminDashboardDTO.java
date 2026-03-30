package com.BankManagmentSystem.dtos.dashboard.adminDashboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardDTO {

    private int totalBanks;
    private int totalBranches;
    private int totalManagers;
    private int totalCustomers;
    private int pendingManagers;
    private int totalTransactions;

}