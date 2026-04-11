package com.BankManagmentSystem.dtos.profile;

import lombok.Data;

@Data
public class ProfileResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String createdAt;

    // customer fields
    private String address;
    private String dateOfBirth;
    private String aadharNumber;
    private String panNumber;

    // manager fields
    private String qualification;
    private Integer experience;

    // branch & bank
    private Long branchId;
    private String branchName;
    private Long bankId;
    private String bankName;
}