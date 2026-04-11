package com.BankManagmentSystem.dtos.dashboard.customerDashboard;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpendingDTO {

    private String month;
    private Double spent;
    private Double received;
}