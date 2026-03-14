package com.BankManagmentSystem.dtos.branch;

import java.time.LocalDateTime;
import lombok.*;

@Data
public class BranchResponseDTO {

    private Long branchId;

    private String name;

    private String city;

    private String address;

    private String bankName;

    private String managerName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}