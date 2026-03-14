package com.BankManagmentSystem.dtos.transaction;

import java.time.LocalDateTime;

import com.BankManagmentSystem.model.TransactionType;
import com.BankManagmentSystem.model.PaymentStatus;

import lombok.*;

@Data
public class TransactionResponseDTO {

    private String transactionId;

    private TransactionType type;

    private Double amount;

    private String description;

    private PaymentStatus status;

    private Double balanceAfter;

    private LocalDateTime transactionDate;
}