package com.BankManagmentSystem.dtos.manager;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
public class ManagerTransferRequestDTO {

    @NotNull
    private Long managerId;

    @NotNull
    private Long targetBranchId;
}