package com.BankManagmentSystem.dtos.account;

import com.BankManagmentSystem.model.enums.AccountType;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class AccountRequestDTO {

    @NotNull
    private Long branchId;

    @NotNull
    private AccountType accountType;

    @PositiveOrZero
    private Double initialDeposit;

    private String nomineeName;

    private String nomineeRelation;
}