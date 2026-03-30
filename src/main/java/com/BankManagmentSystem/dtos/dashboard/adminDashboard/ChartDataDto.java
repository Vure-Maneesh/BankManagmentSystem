package com.BankManagmentSystem.dtos.dashboard.adminDashboard;

import lombok.Data;

@Data
public class ChartDataDto {

    private String label;
    private Long value; // ⚠️ MUST be Long (COUNT returns Long)

    // ✅ REQUIRED constructor for JPQL
    public ChartDataDto(String label, Long value) {
        this.label = label;
        this.value = value;
    }

    // getters & setters
}