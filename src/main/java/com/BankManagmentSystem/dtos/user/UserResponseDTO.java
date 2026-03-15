package com.BankManagmentSystem.dtos.user;

import lombok.Data;

@Data
public class UserResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phone;

    private String role;

    private String status;

    private String createdAt;
}