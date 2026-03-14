package com.BankManagmentSystem.dtos.dashboard;

import lombok.*;

@Data
public class ManagerDashboardDTO {

    private Long totalCustomers;

    private Long totalAccounts;

    private Long pendingAccounts;

    private Long activeAccounts;
}