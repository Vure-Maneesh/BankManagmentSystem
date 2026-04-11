package com.BankManagmentSystem.dtos.account;

import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.model.enums.AccountType;

import lombok.Data;

@Data
public class AccountResponseDTO {

    private Long id;

    private String accountNumber;

    private AccountType accountType;

    private Double balance;

    private AccountStatus status;

    private Long customerId;

    private String customerName;

    private Long branchId;

    private String branchName;

    private String createdAt;
}