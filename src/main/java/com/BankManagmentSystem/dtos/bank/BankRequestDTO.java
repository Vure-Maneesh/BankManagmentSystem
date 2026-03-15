package com.BankManagmentSystem.dtos.bank;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BankRequestDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String ifscCode;

    @NotBlank
    private String address;

}