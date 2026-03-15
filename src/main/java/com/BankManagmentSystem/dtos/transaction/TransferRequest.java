package com.BankManagmentSystem.dtos.transaction;

import lombok.Data;

@Data
public class TransferRequest {

    private String fromAccountNumber;

    private String toAccountNumber;

    private Double amount;

    private String description;
}