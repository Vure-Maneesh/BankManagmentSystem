package com.BankManagmentSystem.dtos.Auth;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterCustomerRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @Size(min = 8, max = 20)
    private String password;

    @NotBlank
    private String phone;

    @NotBlank
    private String address;

    @NotNull
    @Past
    private LocalDate dateOfBirth;

    @NotBlank
    private String aadharNumber;

    @NotBlank
    private String panNumber;
}