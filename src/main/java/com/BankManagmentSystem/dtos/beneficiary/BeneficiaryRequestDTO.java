package com.BankManagmentSystem.dtos.beneficiary;

import lombok.*;

@Data
public class BeneficiaryRequestDTO {

    private String name;

    private String accountNumber;

    private String ifsc;

    private String bankName;
}