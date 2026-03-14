package com.BankManagmentSystem.dtos.account;

import java.time.LocalDateTime;

import com.BankManagmentSystem.model.AccountStatus;
import com.BankManagmentSystem.model.AccountType;

import lombok.*;

@Data
public class AccountResponseDTO {

    private Long accountId;

    private String accountNumber;

    private AccountType accountType;

    private Double balance;

    private AccountStatus status;

    private String branchName;

    private String branchCity;

    private LocalDateTime createdAt;
}