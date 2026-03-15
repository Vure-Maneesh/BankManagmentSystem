package com.BankManagmentSystem.dtos.branch;

import lombok.Data;

@Data
public class BranchResponseDTO {

    private Long id;

    private String name;

    private String address;

    private String city;

    private String state;

    private Long bankId;

    private String bankName;

    private Long managerId;

    private String managerName;

    private Long totalAccounts;

    private String createdAt;
}