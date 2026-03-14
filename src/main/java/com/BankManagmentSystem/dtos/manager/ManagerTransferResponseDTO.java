package com.BankManagmentSystem.dtos.manager;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerTransferResponseDTO {

    private Long managerId;

    private String managerName;

    private Long fromBranchId;

    private Long toBranchId;

    private String message;
}