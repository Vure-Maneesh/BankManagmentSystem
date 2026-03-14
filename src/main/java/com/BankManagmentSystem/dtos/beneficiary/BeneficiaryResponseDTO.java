package com.BankManagmentSystem.dtos.beneficiary;

import lombok.*;

@Data
public class BeneficiaryResponseDTO {

    private Long id;

    private String name;

    private String accountNumber;

    private String ifsc;

    private String bankName;
}