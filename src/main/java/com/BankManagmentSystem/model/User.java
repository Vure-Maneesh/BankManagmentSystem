package com.BankManagmentSystem.model;

import java.time.LocalDate;

import com.BankManagmentSystem.model.enums.KycStatus;
import com.BankManagmentSystem.model.enums.Role;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String phone;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private KycStatus status;

    // Branch for managers
    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;

    // ================= CUSTOMER KYC =================

    private LocalDate dateOfBirth;

    private String address;

    @Column(unique = true)
    private String aadharNumber;

    @Column(unique = true)
    private String panNumber;

    // ================= MANAGER PROFILE =================

    private String qualification;

    private Integer experience; // years

}