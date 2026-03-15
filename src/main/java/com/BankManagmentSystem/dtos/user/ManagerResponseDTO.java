package com.BankManagmentSystem.dtos.user;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ManagerResponseDTO extends UserResponseDTO {

    private Long branchId;

    private String branchName;

    private String qualification;

    private Integer experience;
}