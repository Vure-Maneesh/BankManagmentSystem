package com.BankManagmentSystem.dtos.dashboard.adminDashboard;

import java.util.List;

import lombok.Data;

@Data
public class AdminDashboardResponseDTO {

    private AdminDashboardDTO stats;
    private List<ChartDataDto> managersPerBranch;
    private List<ChartDataDto> accountsPerBranch;
}