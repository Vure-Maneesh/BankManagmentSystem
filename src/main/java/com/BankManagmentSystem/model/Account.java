package com.BankManagmentSystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    @Override
    public String toString() {
        return "Account [id=" + id + ", accountNumber=" + accountNumber + ", customer=" + customer + ", accountType="
                + accountType + ", balance=" + balance + ", status=" + status + "]";
    }

}
