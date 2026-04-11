package com.BankManagmentSystem.dtos.Auth;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phone;

    private Role role;

    private KycStatus status;

    private Long bankId;

    private String bankName;

    private Long branchId;

    private String branchName;

    // Manager fields
    private String qualification;

    private Integer experience;

    // Customer KYC fields
    private String aadharNumber;

    private String panNumber;

    private String address;

    private LocalDate dateOfBirth;

    private String token;
    private LocalDateTime createdAt;
}