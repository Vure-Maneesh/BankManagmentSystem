package com.BankManagmentSystem.dtos.Auth;

import com.BankManagmentSystem.model.KycStatus;
import com.BankManagmentSystem.model.Role;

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

    private String token;

}