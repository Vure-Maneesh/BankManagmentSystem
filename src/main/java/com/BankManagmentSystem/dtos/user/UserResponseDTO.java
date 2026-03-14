package com.BankManagmentSystem.dtos.user;

import lombok.*;

@Data
public class UserResponseDTO {

    private Long userId;

    private String name;

    private String email;

    private String role;

    private String branchName;
}