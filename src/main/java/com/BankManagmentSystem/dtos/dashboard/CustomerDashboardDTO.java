package com.BankManagmentSystem.dtos.dashboard;

import java.util.List;
import com.BankManagmentSystem.dtos.account.AccountResponseDTO;

import lombok.*;

@Data
public class CustomerDashboardDTO {

    private List<AccountResponseDTO> accounts;

    private Double totalBalance;
}