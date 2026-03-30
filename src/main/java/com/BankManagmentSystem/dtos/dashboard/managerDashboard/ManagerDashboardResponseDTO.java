package com.BankManagmentSystem.dtos.dashboard.managerDashboard;

import java.util.List;

import lombok.Data;

@Data
public class ManagerDashboardResponseDTO {

    private ManagerDashboardStatsDTO stats;

    private List<MonthlyChartDTO> accountsPerMonth;

    private List<AccountTypeChartDTO> accountTypeDistribution;
}
