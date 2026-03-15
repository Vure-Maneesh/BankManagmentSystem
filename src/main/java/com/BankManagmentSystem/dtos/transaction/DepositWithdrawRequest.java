package com.BankManagmentSystem.dtos.transaction;

import lombok.Data;

@Data
public class DepositWithdrawRequest {

    private String accountNumber;

    private Double amount;

    private String description;
}