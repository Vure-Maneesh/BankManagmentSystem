package com.BankManagmentSystem.dtos.transaction;

import lombok.Data;

@Data
public class TransactionRequestDTO {
    private long accountNumber;
    private double amount;
    private String description;
    private long beneficiaryId;

}
