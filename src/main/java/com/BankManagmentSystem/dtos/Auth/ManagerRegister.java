package com.BankManagmentSystem.dtos.Auth;

import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class ManagerRegister {

    @NotBlank
    private String name;

    @NotNull
    @Past
    private LocalDate dob;

    @Email
    @NotBlank
    private String email;

    @Pattern(regexp = "^[6-9]\\d{9}$")
    private String mobile;

    @Size(min = 8, max = 20)
    private String password;

    @Size(min = 8, max = 20)
    private String confirmPassword;

    @NotNull
    private Long branchId;
}