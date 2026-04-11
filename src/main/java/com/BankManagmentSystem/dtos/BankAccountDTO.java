package com.BankManagmentSystem.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankAccountDTO {

    private Long id;
    private String accountNumber;
    private String accountType;
    private Double balance;
    private String status;

    private Long customerId;
    private Long branchId;
    private String branchName;
}