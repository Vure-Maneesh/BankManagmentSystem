package com.BankManagmentSystem.dtos.bank;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class BankRequestDTO {

    @NotBlank
    private String bankName;

    @NotBlank
    private String ifscCode;

    @NotBlank
    private String headOffice;
}