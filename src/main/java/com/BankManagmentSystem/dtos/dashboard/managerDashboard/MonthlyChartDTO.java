package com.BankManagmentSystem.dtos.dashboard.managerDashboard;

public class MonthlyChartDTO {

    private String month;
    private Long count;

    // ✅ REQUIRED constructor for JPQL
    public MonthlyChartDTO(String month, Long count) {
        this.month = month;
        this.count = count;
    }

    // getters
    public String getMonth() {
        return month;
    }

    public Long getCount() {
        return count;
    }
}