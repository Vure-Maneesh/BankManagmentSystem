package com.BankManagmentSystem.dtos.transaction;

import com.BankManagmentSystem.model.TransactionType;
import com.BankManagmentSystem.model.PaymentStatus;

import lombok.Data;

@Data
public class TransactionResponseDTO {

    private Long id;

    private String transactionId;

    private TransactionType type;

    private Double amount;

    private String description;

    private String fromAccountNumber;

    private String toAccountNumber;

    private String accountNumber;

    private Double balance;

    private PaymentStatus status;

    private String createdAt;
}