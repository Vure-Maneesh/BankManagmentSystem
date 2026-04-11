package com.BankManagmentSystem.dtos.dashboard.managerDashboard;

import com.BankManagmentSystem.model.enums.AccountType;

public class AccountTypeChartDTO {

    private AccountType accountType;
    private Long count;

    // ✅ REQUIRED constructor (IMPORTANT)
    public AccountTypeChartDTO(AccountType accountType, Long count) {
        this.accountType = accountType;
        this.count = count;
    }

    // getters
    public AccountType getAccountType() {
        return accountType;
    }

    public Long getCount() {
        return count;
    }
}