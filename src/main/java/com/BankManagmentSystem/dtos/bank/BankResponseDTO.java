package com.BankManagmentSystem.dtos.bank;

import lombok.Data;

@Data
public class BankResponseDTO {

    private Long bankId;

    private String bankName;

    private String ifscCode;

    private String headOffice;

    private String createdAt;
}