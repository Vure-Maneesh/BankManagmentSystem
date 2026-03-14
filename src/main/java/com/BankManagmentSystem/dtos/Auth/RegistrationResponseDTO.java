package com.BankManagmentSystem.dtos.Auth;

import com.BankManagmentSystem.model.KycStatus;
import com.BankManagmentSystem.model.Role;

import lombok.*;

@Data
public class RegistrationResponseDTO {

    private Long userId;

    private String name;

    private String email;

    private String mobile;

    private Role role;

    private KycStatus status;

    private Long branchId;

    private Long bankId;

    private String branchName;

    private String bankName;

    private String message;

    private String token;
}