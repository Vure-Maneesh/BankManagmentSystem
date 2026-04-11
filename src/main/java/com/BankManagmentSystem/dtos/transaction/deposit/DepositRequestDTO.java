package com.BankManagmentSystem.dtos.transaction.deposit;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepositRequestDTO {

    private String accountNumber;
    private Double amount;
    private String description;
}