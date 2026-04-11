package com.BankManagmentSystem.dtos.branch;

import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.model.enums.AccountType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerAccountSummaryDTO {

    private String name;
    private String accountNumber;
    private String Email;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @PositiveOrZero(message = "Initial deposit cannot be negative")
    private Double initialDeposit;

    @Size(max = 100, message = "Nominee name should not exceed 100 characters")
    private String nomineeName;

    @Size(max = 50, message = "Nominee relation should not exceed 50 characters")
    private String nomineeRelation;

    private String branchName;

    private double balance;

    private AccountStatus status;

}
