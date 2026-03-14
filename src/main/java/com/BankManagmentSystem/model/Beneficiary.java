package com.BankManagmentSystem.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Beneficiary extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String accountNumber;

    private String ifsc;

    private String bankName;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;
}