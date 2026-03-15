package com.BankManagmentSystem.dtos.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterManagerRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @Size(min = 8, max = 20)
    private String password;

    @NotBlank
    private String phone;

    @NotNull
    private Long branchId;

    @NotBlank
    private String qualification;

    @NotNull
    private Integer experience;
}