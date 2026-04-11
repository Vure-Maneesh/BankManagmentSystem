package com.BankManagmentSystem.model;

import com.BankManagmentSystem.model.enums.AccountStatus;
import com.BankManagmentSystem.model.enums.AccountType;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 11)
    private String accountNumber;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User customer;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    @JsonIgnore
    private Branch branch;

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    private Double balance = 0.0;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

}