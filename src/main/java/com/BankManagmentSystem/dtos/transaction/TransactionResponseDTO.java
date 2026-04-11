package com.BankManagmentSystem.dtos.transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponseDTO {

    private Long id; // ✅ REQUIRED

    private String transactionId;

    private String accountNumber;

    private Double amount;

    private String type; // DEPOSIT / WITHDRAW

    private String status;

    private String description; // ✅ rename from message

    private Double balance; // ✅ REQUIRED

    private String createdAt; // ✅ REQUIRED (string for Angular)

    private String fromAccountNumber;
    private String toAccountNumber;
}