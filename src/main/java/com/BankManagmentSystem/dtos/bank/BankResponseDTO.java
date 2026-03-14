package com.BankManagmentSystem.dtos.bank;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BankResponseDTO {

    private Long bankId;

    private String bankName;

    private String ifscCode;

    private String headOffice;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}