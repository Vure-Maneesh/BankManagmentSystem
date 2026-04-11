package com.BankManagmentSystem.dtos.manager;

import com.BankManagmentSystem.model.enums.KycStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerApprovalResponseDTO {

    private Long managerId;

    private String name;

    private KycStatus status;

    private String message;
}