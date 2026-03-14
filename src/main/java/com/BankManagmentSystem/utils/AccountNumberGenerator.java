package com.BankManagmentSystem.utils;

import com.BankManagmentSystem.model.Account;

public class AccountNumberGenerator {

    public String generateAccountNumber(Account account) {

        String branchCode = account.getCustomer()
                .getBranch()
                .getBranchId()
                .toString();

        String timestamp = String.valueOf(System.currentTimeMillis());

        return branchCode + timestamp.substring(timestamp.length() - 6);
    }

}
